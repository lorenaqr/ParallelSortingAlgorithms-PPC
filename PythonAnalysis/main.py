"""Gera as figuras e tabelas que respondem às três research questions.

Uso:
    python main.py

Lê ParallelSorting/results_7-12.csv (único conjunto de dados usado: grelha de
granularidade adequada a cada tamanho, padrão Uniform) e escreve os resultados
em PythonAnalysis/graphs/ (figuras) e .../tabelas/ (tabelas em CSV).
"""

import pandas as pd

from csv_reader import csv_reader
from metrics import (
    add_speedup,
    add_tasks_per_thread,
    apply_tuning,
    granularity_peaks,
    sequential_medians,
    summarise,
    table_granularity,
    table_speedup,
    table_strategy,
    tuning_granularity,
)
from plots import (
    fig_granularity_curves,
    fig_granularity_heatmap,
    fig_speedup_vs_size,
    fig_speedup_vs_tasks,
    fig_speedup_vs_threads,
    fig_strategy_compare,
)
from utils import (
    CSV_MAIN,
    N_THREADS,
    OUT_DIR,
    SIZE_LABEL,
    TABLES_DIR,
    TUNING_THREADS,
)
pd.set_option("display.width", 140)
pd.set_option("display.max_columns", 30)


def _print_table(title, frame, cols, digits=2):
    print(f"\n{title}")
    view = frame[cols].copy()
    for col in view.columns:
        if view[col].dtype.kind == "f":
            view[col] = view[col].round(digits)
    print(view.to_string(index=False))


def _save_csv(frame, name):
    path = TABLES_DIR / name
    frame.to_csv(path, index=False)
    print(f"  -> {path.name}")


def main():
    # ------------------------------------------------------------------
    # 1. Dados
    # ------------------------------------------------------------------
    print("A carregar dados...")
    main_df = csv_reader(CSV_MAIN)     # grelha de granularidade correta por tamanho

    uniform_main = add_speedup(main_df.query("input_pattern == 'Uniform'"))
    seq_med = sequential_medians(main_df)

    # granularidade de afinação por (tamanho, algoritmo, versão)
    tuning = tuning_granularity(uniform_main, TUNING_THREADS)
    tuned = apply_tuning(uniform_main, tuning)

    # ------------------------------------------------------------------
    # 2. Tabelas
    # ------------------------------------------------------------------
    print("\nA construir tabelas...")
    tab_rq1 = table_speedup(tuned, seq_med)
    tab_rq2 = table_strategy(uniform_main, tuning)
    tab_gran_all = table_granularity(uniform_main, threads=None)
    tab_rq3 = tab_gran_all[tab_gran_all.threads == N_THREADS].copy()
    peaks = granularity_peaks(tab_rq3)

    _save_csv(tab_rq1, "tabela_rq1_speedup.csv")
    _save_csv(tab_rq2, "tabela_rq2_strategy.csv")
    _save_csv(tab_rq3, "tabela_rq3_granularity.csv")
    _save_csv(peaks, "tabela_rq3_peaks.csv")

    # ------------------------------------------------------------------
    # 3. Figuras
    # ------------------------------------------------------------------
    print("\nA gerar figuras...")

    # RQ1
    fig_speedup_vs_threads(tab_rq1, OUT_DIR / "rq1_speedup_vs_threads.png")
    fig_speedup_vs_size(tab_rq1, OUT_DIR / "rq1_speedup_vs_size.png")

    # RQ2
    fig_strategy_compare(tab_rq2, OUT_DIR / "rq2_strategy_compare.png")

    union = add_tasks_per_thread(uniform_main)
    tasks_tab = summarise(
        union,
        [
            "array_size",
            "algorithm",
            "version",
            "threads",
            "granularity",
            "tasks_per_thread",
        ],
    )
    fig_speedup_vs_tasks(tasks_tab, OUT_DIR / "rq2_speedup_vs_tasks.png")
    fig_granularity_curves(tasks_tab, OUT_DIR / "rq3_granularity_curves.png")
    fig_granularity_heatmap(
        tab_gran_all, size=33554432, path=OUT_DIR / "rq3_granularity_heatmap_2e25.png"
    )

    # ------------------------------------------------------------------
    # 4. Resumo no terminal
    # ------------------------------------------------------------------
    print("\n" + "=" * 78)
    print("RESUMO")
    print("=" * 78)

    _print_table(
        f"RQ1 - speedup com {N_THREADS} threads (granularidade afinada)",
        tab_rq1[tab_rq1.threads == N_THREADS].assign(
            size=lambda d: d.array_size.map(SIZE_LABEL)
        ),
        ["size", "algorithm", "version", "granularidade", "speedup", "ci_lo", "ci_hi", "eficiencia"],
    )

    print(f"\nEficiência (Sp/N) com {N_THREADS} threads:")
    eff = (
        tab_rq1[tab_rq1.threads == N_THREADS]
        .assign(size=lambda d: d.array_size.map(SIZE_LABEL))
        .pivot_table(index=["algorithm", "version"], columns="size", values="eficiencia")
    )
    print(eff.round(3).to_string())

    _print_table(
        f"\nRQ2 - A (Fork/Join) vs B (Master/Worker), {N_THREADS} threads",
        tab_rq2[tab_rq2.threads == N_THREADS].assign(
            size=lambda d: d.array_size.map(SIZE_LABEL)
        ),
        ["size", "algorithm", "version", "granularidade", "speedup", "ci_lo", "ci_hi"],
    )

    print("\nRQ3 - granularidade ótima (8 threads); '*' = patamar estatisticamente empata:")
    print(
        peaks[["size", "algorithm", "version", "melhor_gran", "melhor_speedup", "tasks_per_thread", "patamar"]]
        .assign(melhor_speedup=lambda d: d.melhor_speedup.round(2), tasks_per_thread=lambda d: d.tasks_per_thread.round(2))
        .to_string(index=False)
    )

    print(f"\nFiguras e tabelas em: {OUT_DIR}")


if __name__ == "__main__":
    main()
