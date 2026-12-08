"""Cálculo de speedup, intervalos de confiança e tabelas de suporte às RQs.

Convenções usadas em todo o projeto:
  * speedup emparelhado por repetição: Sp_i = T_seq[i] / T_par[i]
    (a mesma repetição usa o mesmo array gerado, logo o emparelhamento remove
    a variabilidade do input);
  * estimativa = mediana das 30 repetições;
  * incerteza = IC 95% bootstrap da mediana.
"""

import numpy as np
import pandas as pd

from utils import (
    BOOTSTRAP_SAMPLES,
    BOOTSTRAP_SEED,
    N_THREADS,
    PARALLEL_VERSIONS,
    SEQ_VERSION,
    SIZE_LABEL,
    TUNING_THREADS,
)

KEY = ["num_rep", "array_size", "input_pattern", "algorithm"]


# ---------------------------------------------------------------------------
# Preparação dos dados
# ---------------------------------------------------------------------------

def add_speedup(df):
    """Devolve apenas as linhas paralelas com a coluna `speedup` emparelhada."""
    seq = (
        df[df.version == SEQ_VERSION][KEY + ["execution_time_ns"]]
        .rename(columns={"execution_time_ns": "sequential_time_ns"})
    )
    par = df[df.version != SEQ_VERSION].merge(
        seq, on=KEY, how="left", validate="many_to_one"
    )
    par["speedup"] = par.sequential_time_ns / par.execution_time_ns
    return par.dropna(subset=["speedup"]).copy()


def add_tasks_per_thread(df):
    """Número de tarefas por thread = (tamanho / granularidade) / threads."""
    out = df.copy()
    out["tasks_per_thread"] = (
        out.array_size / out.granularity / out.threads
    )
    return out


def sequential_medians(df):
    """Mediana do tempo sequencial (ns) por tamanho, padrão e algoritmo."""
    return (
        df[df.version == SEQ_VERSION]
        .groupby(["array_size", "input_pattern", "algorithm"])
        .execution_time_ns.median()
        .rename("sequential_median_ns")
    )


# ---------------------------------------------------------------------------
# Estatística
# ---------------------------------------------------------------------------

def bootstrap_ci(values, samples=BOOTSTRAP_SAMPLES, seed=BOOTSTRAP_SEED):
    """IC 95% bootstrap da mediana."""
    x = np.asarray(values, dtype=float)
    x = x[~np.isnan(x)]
    if x.size == 0:
        return (np.nan, np.nan)
    if x.size == 1:
        return (x[0], x[0])
    rng = np.random.default_rng(seed)
    idx = rng.integers(0, x.size, (samples, x.size))
    medians = np.median(x[idx], axis=1)
    lo, hi = np.percentile(medians, [2.5, 97.5])
    return (float(lo), float(hi))


def summarise(df, keys, value="speedup"):
    """Mediana + IC 95% bootstrap + n, agrupado por `keys`."""
    rows = []
    for key, group in df.groupby(keys, dropna=True):
        key = key if isinstance(key, tuple) else (key,)
        lo, hi = bootstrap_ci(group[value].values)
        rows.append((*key, len(group), float(np.median(group[value])), lo, hi))
    return pd.DataFrame(rows, columns=[*keys, "n", "mediana", "ci_lo", "ci_hi"])


# ---------------------------------------------------------------------------
# Escolha de granularidade (afinação)
# ---------------------------------------------------------------------------

def tuning_granularity(df_speedup, tune_threads=TUNING_THREADS):
    """Granularidade que maximiza o speedup médio em `tune_threads`.

    A escolha é feita uma única vez por (tamanho, algoritmo, versão) para que
    a mesma granularidade seja usada em todas as contagens de threads. Assim
    as curvas da RQ1/RQ2 não misturam granularidades diferentes ponto a ponto
    e a análise da granularidade fica isolada na RQ3.
    """
    sub = df_speedup[df_speedup.threads.isin(tune_threads)]
    per_cell = (
        sub.groupby(["array_size", "algorithm", "version", "granularity", "threads"])
        .speedup.median()
        .rename("sp")
        .reset_index()
    )
    score = (
        per_cell.groupby(["array_size", "algorithm", "version", "granularity"])
        .sp.mean()
        .reset_index()
    )
    best = score.loc[
        score.groupby(["array_size", "algorithm", "version"]).sp.idxmax()
    ]
    return (
        best.set_index(["array_size", "algorithm", "version"])
        .granularity.astype(int)
        .rename("granularity")
    )


def apply_tuning(df_speedup, tuning):
    """Filtra as linhas que usam a granularidade de afinação de cada configuração."""
    wanted = tuning.reindex(
        pd.MultiIndex.from_arrays(
            [df_speedup.array_size, df_speedup.algorithm, df_speedup.version]
        )
    ).values
    return df_speedup[df_speedup.granularity.values == wanted].copy()


# ---------------------------------------------------------------------------
# RQ1: speedup vs threads
# ---------------------------------------------------------------------------

def table_speedup(tuned, seq_med):
    """Tabela 1: Sp, IC 95% e eficiência por (tamanho, algoritmo, versão, threads)."""
    tab = summarise(tuned, ["array_size", "algorithm", "version", "threads"])
    tab["eficiencia"] = tab.mediana / tab.threads
    time_ms = (
        tuned.groupby(["array_size", "algorithm", "version", "threads"])
        .execution_time_ns.median()
        .div(1e6)
        .rename("tempo_ms")
        .reset_index()
    )
    tab = tab.merge(
        time_ms, on=["array_size", "algorithm", "version", "threads"], how="left"
    )

    gran = (
        tuned.groupby(["array_size", "algorithm", "version", "threads"])
        .granularity.first()
        .rename("granularidade")
        .reset_index()
    )
    tab = tab.merge(
        gran, on=["array_size", "algorithm", "version", "threads"], how="left"
    )

    seq_ms = (
        seq_med.reset_index()
        .query("input_pattern == 'Uniform'")
        .assign(tempo_seq_ms=lambda d: d.sequential_median_ns / 1e6)
        [["array_size", "algorithm", "tempo_seq_ms"]]
    )
    tab = tab.merge(seq_ms, on=["array_size", "algorithm"], how="left")
    tab = tab.sort_values(["algorithm", "version", "array_size", "threads"])
    return tab[
        [
            "array_size",
            "algorithm",
            "version",
            "threads",
            "granularidade",
            "tempo_ms",
            "tempo_seq_ms",
            "mediana",
            "ci_lo",
            "ci_hi",
            "eficiencia",
        ]
    ].rename(columns={"mediana": "speedup"})


# ---------------------------------------------------------------------------
# RQ2: Fork/Join (A) vs Master/Worker (B)
# ---------------------------------------------------------------------------

def paired_speedup(df_speedup, size, algorithm, version, threads, granularity):
    """Speedup por repetição numa célula concreta (indexado por num_rep)."""
    sub = df_speedup[
        (df_speedup.array_size == size)
        & (df_speedup.algorithm == algorithm)
        & (df_speedup.version == version)
        & (df_speedup.threads == threads)
        & (df_speedup.granularity == granularity)
    ]
    return sub.set_index("num_rep").speedup.sort_index()


def table_strategy(df_speedup, tuning, threads=N_THREADS):
    """Tabela 3: A vs B com diferença emparelhada e respetivo IC 95%."""
    rows = []
    for size in sorted(df_speedup.array_size.unique()):
        for algorithm in sorted(df_speedup.algorithm.unique()):
            sp = {}
            gran = {}
            for version in PARALLEL_VERSIONS:
                g = int(tuning.loc[(size, algorithm, version)])
                gran[version] = g
                sp[version] = paired_speedup(
                    df_speedup, size, algorithm, version, threads, g
                )

            a, b = sp["Fork/Join"], sp["Master/Worker"]
            common = a.index.intersection(b.index)
            diff = (a.loc[common] - b.loc[common]).values
            lo, hi = bootstrap_ci(diff)

            for version in PARALLEL_VERSIONS:
                v_lo, v_hi = bootstrap_ci(sp[version].values)
                rows.append(
                    {
                        "array_size": size,
                        "algorithm": algorithm,
                        "version": version,
                        "threads": threads,
                        "granularidade": gran[version],
                        "speedup": float(np.median(sp[version].values)),
                        "ci_lo": v_lo,
                        "ci_hi": v_hi,
                    }
                )

            rows.append(
                {
                    "array_size": size,
                    "algorithm": algorithm,
                    "version": "A - B",
                    "threads": threads,
                    "granularidade": np.nan,
                    "speedup": float(np.median(diff)),
                    "ci_lo": lo,
                    "ci_hi": hi,
                    "frac_A_melhor": float(np.mean(diff > 0)),
                }
            )
    return pd.DataFrame(rows).assign(
        granularidade=lambda d: d.granularidade.astype("Int64")
    )


# ---------------------------------------------------------------------------
# RQ3: granularidade
# ---------------------------------------------------------------------------

def table_granularity(df_speedup, threads=N_THREADS):
    """Tabela 4: para cada célula, Sp em todas as granularidades + ótimo + patamar.

    O "patamar" são as granularidades cujo IC 95% se sobrepõe ao IC do máximo,
    ou seja, as que não podem ser distinguidas estatisticamente do melhor valor.
    Passar `threads=None` para incluir todas as contagens de threads (heatmap).
    """
    rows = []
    keys = ["array_size", "algorithm", "version", "threads"]
    sub = df_speedup if threads is None else df_speedup[df_speedup.threads == threads]

    for key, group in sub.groupby(keys):
        size, algorithm, version, th = key
        per_gran = summarise(group, ["granularity"])
        per_gran["tasks_per_thread"] = (
            size / per_gran.granularity / th
        )
        best = per_gran.loc[per_gran.mediana.idxmax()]

        plateau = per_gran[
            (per_gran.ci_hi >= best.mediana)
            & (per_gran.ci_lo <= best.ci_hi)
        ].granularity.tolist()

        for _, r in per_gran.iterrows():
            rows.append(
                {
                    "array_size": size,
                    "algorithm": algorithm,
                    "version": version,
                    "threads": th,
                    "granularidade": int(r.granularity),
                    "tasks_per_thread": r.tasks_per_thread,
                    "speedup": r.mediana,
                    "ci_lo": r.ci_lo,
                    "ci_hi": r.ci_hi,
                    "melhor_gran": int(best.granularity),
                    "melhor_speedup": best.mediana,
                    "no_patamar": int(r.granularity) in plateau,
                }
            )

    out = pd.DataFrame(rows)
    return out.sort_values(["algorithm", "version", "array_size", "granularidade"])


def granularity_peaks(tab_gran):
    """Resumo do ótimo e do patamar por célula (uma linha por célula)."""
    cols = [
        "array_size",
        "algorithm",
        "version",
        "threads",
        "melhor_gran",
        "melhor_speedup",
    ]
    peaks = (
        tab_gran[cols]
        .drop_duplicates()
        .sort_values(["algorithm", "version", "array_size"])
    )
    plateau = (
        tab_gran[tab_gran.no_patamar]
        .groupby(["array_size", "algorithm", "version", "threads"])
        .granularidade.agg(lambda s: ", ".join(str(int(v)) for v in s))
        .rename("patamar")
        .reset_index()
    )
    peaks = peaks.merge(
        plateau, on=["array_size", "algorithm", "version", "threads"], how="left"
    )
    peaks["tasks_per_thread"] = (
        peaks.array_size / peaks.melhor_gran / peaks.threads
    )
    peaks["size"] = peaks.array_size.map(SIZE_LABEL)
    return peaks


def format_pow2(value):
    """2^15 para os rótulos das figuras."""
    k = int(round(np.log2(value)))
    return f"2^{k}"
