"""Figuras do relatório.

Cada função recebe DataFrames já agregados (ver metrics.py) e grava um PNG em
OUT_DIR. Os rótulos ficam em inglês porque é a língua do relatório; os
comentários seguem a língua do resto do projeto.
"""

import matplotlib

matplotlib.use("Agg")

import matplotlib.pyplot as plt
import numpy as np
from matplotlib.lines import Line2D
from matplotlib.patches import Patch
from matplotlib.ticker import FuncFormatter, LogLocator, NullFormatter

from utils import (
    ALGORITHMS,
    COLORS,
    DPI,
    N_THREADS,
    PARALLEL_VERSIONS,
    SIZE_COLORS,
    STRATEGY_LABEL,
    THREADS,
)


# ---------------------------------------------------------------------------
# auxiliares
# ---------------------------------------------------------------------------

def _style():
    plt.rcParams.update(
        {
            "figure.dpi": DPI,
            "savefig.dpi": DPI,
            "font.size": 9,
            "axes.grid": True,
            "grid.alpha": 0.3,
            "grid.linestyle": ":",
            "axes.spines.top": False,
            "axes.spines.right": False,
            "axes.titlesize": 10,
            "axes.titleweight": "bold",
            "legend.frameon": False,
            "legend.fontsize": 8,
        }
    )


def _save(fig, path):
    fig.savefig(path, bbox_inches="tight")
    plt.close(fig)
    print(f"  -> {path.name}")


def _size_label(size):
    """2^15 em notação matemática (para eixos e legendas)."""
    return f"$2^{{{int(np.log2(size))}}}$"


def _size_handles():
    return [
        Line2D([], [], color=SIZE_COLORS[s], marker="o", ms=4, lw=1.6, label=_size_label(s))
        for s in sorted(SIZE_COLORS)
    ]


def _pow2_formatter():
    def fmt(value, _pos):
        if value <= 0:
            return ""
        k = np.log2(value)
        if abs(k - round(k)) > 1e-9:
            return ""
        k = int(round(k))
        if k == 0:
            return "1"
        if k == 1:
            return "2"
        if k < 0:
            return f"1/{2 ** (-k)}"
        return f"2^{k}"

    return FuncFormatter(fmt)


def _tasks_axis(ax):
    ax.set_xscale("log", base=2)
    ax.xaxis.set_major_locator(LogLocator(base=2))
    ax.xaxis.set_minor_formatter(NullFormatter())
    ax.xaxis.set_major_formatter(_pow2_formatter())


def _annotate_bars(ax, bars, fmt="{:.2f}"):
    for bar in bars:
        height = bar.get_height()
        above = height >= 0
        ax.annotate(
            fmt.format(height),
            xy=(bar.get_x() + bar.get_width() / 2, height),
            xytext=(0, 3 if above else -10),
            textcoords="offset points",
            ha="center",
            va="bottom" if above else "top",
            fontsize=7,
        )


def _outside_legend(fig, handles, labels=None, ncol=4, title=None):
    legend = fig.legend(
        handles,
        labels if labels is not None else [h.get_label() for h in handles],
        loc="outside upper center",
        ncol=ncol,
        title=title,
    )
    if title:
        legend.get_title().set_fontweight("bold")
        legend.get_title().set_fontsize(10)
    return legend


# ---------------------------------------------------------------------------
# RQ1
# ---------------------------------------------------------------------------

def fig_speedup_vs_threads(tab, path):
    """Sp vs threads, um painel por (algoritmo, versão), linha por tamanho."""
    _style()
    fig, axes = plt.subplots(
        2, 2, figsize=(9, 6.4), sharex=True, sharey=True, constrained_layout=True
    )

    for ax, (algorithm, version) in zip(
        axes.flat, [(a, v) for a in ALGORITHMS for v in PARALLEL_VERSIONS]
    ):
        sub = tab[(tab.algorithm == algorithm) & (tab.version == version)]
        for size in sorted(sub.array_size.unique()):
            s = sub[sub.array_size == size].sort_values("threads")
            yerr = np.vstack([s.speedup - s.ci_lo, s.ci_hi - s.speedup])
            ax.errorbar(
                s.threads,
                s.speedup,
                yerr=yerr,
                color=SIZE_COLORS[size],
                marker="o",
                ms=4,
                lw=1.6,
                capsize=3,
                elinewidth=0.9,
                label=_size_label(size),
            )

        ax.plot(THREADS, THREADS, ls="--", lw=1, color="0.35")
        ax.axhline(1, color="0.55", lw=1, ls=":")
        ax.set_xscale("log", base=2)
        ax.set_xticks(THREADS)
        ax.get_xaxis().set_major_formatter(FuncFormatter(lambda v, _: f"{int(v)}"))
        ax.set_title(f"{algorithm} - {STRATEGY_LABEL[version]}")
        ax.set_ylim(0, 9)

    for ax in axes[-1]:
        ax.set_xlabel("threads")
    for ax in axes[:, 0]:
        ax.set_ylabel("speedup  $S_p = T_{seq}/T_{par}$")

    handles = _size_handles() + [
        Line2D([], [], color="0.35", ls="--", lw=1, label="ideal ($S_p = N$)")
    ]
    _outside_legend(fig, handles, ncol=4, title="RQ1 - parallel vs sequential speedup")
    _save(fig, path)


def fig_speedup_vs_size(tab, path):
    """Sp vs tamanho do array, 8 threads, barras agrupadas por versão."""
    _style()
    fig, axes = plt.subplots(1, 2, figsize=(9, 3.8), sharey=True, constrained_layout=True)
    data = tab[tab.threads == N_THREADS]
    sizes = sorted(data.array_size.unique())
    x = np.arange(len(sizes))
    width = 0.36

    for ax, algorithm in zip(axes, ALGORITHMS):
        for offset, version in zip((-width / 2, width / 2), PARALLEL_VERSIONS):
            sub = (
                data[(data.algorithm == algorithm) & (data.version == version)]
                .set_index("array_size")
                .reindex(sizes)
            )
            yerr = np.vstack([sub.speedup - sub.ci_lo, sub.ci_hi - sub.speedup])
            bars = ax.bar(
                x + offset,
                sub.speedup,
                width,
                yerr=yerr,
                capsize=3,
                color=COLORS[version],
                edgecolor="white",
                linewidth=0.5,
            )
            _annotate_bars(ax, bars)

        ax.axhline(N_THREADS, color="0.35", ls="--", lw=1)
        ax.axhline(1, color="0.55", ls=":", lw=1)
        ax.set_xticks(x)
        ax.set_xticklabels([_size_label(s) for s in sizes])
        ax.set_title(algorithm)
        ax.set_xlabel("array size")
        ax.set_ylim(0, 9)

    axes[0].set_ylabel("speedup at 8 threads")

    handles = [
        Patch(color=COLORS[v], label=STRATEGY_LABEL[v]) for v in PARALLEL_VERSIONS
    ] + [
        Line2D([], [], color="0.35", ls="--", lw=1, label="ideal ($S_p = N = 8$)"),
        Line2D([], [], color="0.55", ls=":", lw=1, label="$S_p = 1$ (no gain)"),
    ]
    _outside_legend(fig, handles, ncol=4, title="RQ1 - speedup by array size (8 threads)")
    _save(fig, path)


# ---------------------------------------------------------------------------
# RQ2
# ---------------------------------------------------------------------------

def fig_strategy_compare(tab_strategy, path):
    """A (Fork/Join) vs B (Master/Worker): valores absolutos e diferença."""
    _style()
    fig, axes = plt.subplots(1, 2, figsize=(9.5, 3.9), constrained_layout=True)

    # (a) speedups no 2^25
    ax = axes[0]
    t = tab_strategy[
        (tab_strategy.threads == N_THREADS) & (tab_strategy.array_size == 33554432)
    ]
    x = np.arange(len(ALGORITHMS))
    width = 0.36
    for offset, version in zip((-width / 2, width / 2), PARALLEL_VERSIONS):
        sub = t[t.version == version].set_index("algorithm").reindex(ALGORITHMS)
        yerr = np.vstack([sub.speedup - sub.ci_lo, sub.ci_hi - sub.speedup])
        bars = ax.bar(
            x + offset,
            sub.speedup,
            width,
            yerr=yerr,
            capsize=3,
            color=COLORS[version],
            edgecolor="white",
            linewidth=0.5,
        )
        _annotate_bars(ax, bars)
    ax.axhline(N_THREADS, color="0.35", ls="--", lw=1)
    ax.set_xticks(x)
    ax.set_xticklabels(ALGORITHMS)
    ax.set_ylabel("speedup at 8 threads")
    ax.set_title("(a) $2^{25}$ elements")
    ax.set_ylim(0, 9)

    # (b) diferença emparelhada A - B, por tamanho
    ax = axes[1]
    d = tab_strategy[tab_strategy.version == "A - B"]
    sizes = sorted(d.array_size.unique())
    x = np.arange(len(sizes))
    width = 0.36
    for offset, algorithm in zip((-width / 2, width / 2), ALGORITHMS):
        sub = d[d.algorithm == algorithm].set_index("array_size").reindex(sizes)
        yerr = np.vstack([sub.speedup - sub.ci_lo, sub.ci_hi - sub.speedup])
        bars = ax.bar(
            x + offset,
            sub.speedup,
            width,
            yerr=yerr,
            capsize=3,
            color=COLORS[algorithm],
            edgecolor="white",
            linewidth=0.5,
        )
        _annotate_bars(ax, bars, "{:+.2f}")
    ax.axhline(0, color="0.25", lw=1)
    ax.set_xticks(x)
    ax.set_xticklabels([_size_label(s) for s in sizes])
    ax.set_xlabel("array size")
    ax.set_ylabel("$S_p(A) - S_p(B)$")
    ax.set_title("(b) paired difference, 8 threads")
    low, high = ax.get_ylim()
    ax.set_ylim(low, high * 1.25)

    handles = [
        Patch(color=COLORS[v], label=STRATEGY_LABEL[v]) for v in PARALLEL_VERSIONS
    ] + [
        Line2D([], [], color="0.35", ls="--", lw=1, label="ideal ($N = 8$)"),
        Patch(color=COLORS["MergeSort"], label="MergeSort"),
        Patch(color=COLORS["QuickSort"], label="QuickSort"),
    ]
    _outside_legend(fig, handles, ncol=5, title="RQ2 - Fork/Join (A) vs Master/Worker (B)")
    _save(fig, path)


# ---------------------------------------------------------------------------
# RQ2 / RQ3: curvas ao longo da granularidade
# ---------------------------------------------------------------------------

def fig_speedup_vs_tasks(tasks_tab, path):
    """Sp vs tarefas por thread, por estratégia: 2 colunas (algorithm) x 3 linhas (tamanho)."""
    _style()
    data = tasks_tab[tasks_tab.threads == N_THREADS]
    sizes = sorted(data.array_size.unique())
    fig, axes = plt.subplots(
        len(sizes), 2, figsize=(9.5, 9), sharex="col", constrained_layout=True
    )

    for col, algorithm in enumerate(ALGORITHMS):
        for row, size in enumerate(sizes):
            ax = axes[row, col]
            panel = data[(data.algorithm == algorithm) & (data.array_size == size)]

            for version in PARALLEL_VERSIONS:
                sub = (
                    panel[panel.version == version]
                    .groupby("tasks_per_thread", as_index=False)
                    .mediana.median()
                    .sort_values("tasks_per_thread")
                )
                ax.plot(
                    sub.tasks_per_thread,
                    sub.mediana,
                    color=COLORS[version],
                    lw=1.7,
                    marker="o",
                    ms=3.5,
                    mec="white",
                    mew=0.4,
                )

            ax.axvline(1, color="0.55", ls=":", lw=1)
            _tasks_axis(ax)
            ax.set_ylim(0, 6.2)
            ax.set_title(f"{algorithm} - {_size_label(size)}")
            if row == len(sizes) - 1:
                ax.set_xlabel("tasks per thread  (size / granularity / N)")
            if col == 0:
                ax.set_ylabel("speedup at 8 threads")

    handles = [
        Line2D([], [], color=COLORS[v], lw=1.8, marker="o", ms=4, label=STRATEGY_LABEL[v])
        for v in PARALLEL_VERSIONS
    ] + [
        Line2D([], [], color="0.55", ls=":", lw=1, label="1 task/thread"),
    ]
    _outside_legend(
        fig, handles, ncol=4, title="RQ2 - speedup along the granularity range (8 threads)"
    )
    _save(fig, path)


def fig_granularity_curves(tasks_tab, path):
    """Sp vs tarefas por thread: um painel por (algoritmo, versão), linha por tamanho."""
    _style()
    data = tasks_tab[tasks_tab.threads == N_THREADS]
    fig, axes = plt.subplots(
        2, 2, figsize=(9.5, 6.6), sharex=True, constrained_layout=True
    )

    for ax, (algorithm, version) in zip(
        axes.flat, [(a, v) for a in ALGORITHMS for v in PARALLEL_VERSIONS]
    ):
        sub = data[(data.algorithm == algorithm) & (data.version == version)]
        for size in sorted(sub.array_size.unique()):
            s = (
                sub[sub.array_size == size]
                .groupby("tasks_per_thread")
                .agg(
                    mediana=("mediana", "median"),
                    ci_lo=("ci_lo", "min"),
                    ci_hi=("ci_hi", "max"),
                )
                .reset_index()
                .sort_values("tasks_per_thread")
            )
            ax.plot(
                s.tasks_per_thread,
                s.mediana,
                color=SIZE_COLORS[size],
                marker="o",
                ms=3.5,
                lw=1.6,
                label=_size_label(size),
            )
            ax.fill_between(
                s.tasks_per_thread,
                s.ci_lo,
                s.ci_hi,
                color=SIZE_COLORS[size],
                alpha=0.18,
                lw=0,
            )
            best = s.loc[s.mediana.idxmax()]
            ax.plot(
                best.tasks_per_thread,
                best.mediana,
                marker="*",
                ms=11,
                color=SIZE_COLORS[size],
                mec="black",
                mew=0.4,
                zorder=5,
            )

        ax.axvline(1, color="0.55", ls=":", lw=1)
        _tasks_axis(ax)
        ax.set_ylim(0, 6.2)
        ax.set_title(f"{algorithm} - {STRATEGY_LABEL[version]}")

    for ax in axes[-1]:
        ax.set_xlabel("tasks per thread  (size / granularity / N)")
    for ax in axes[:, 0]:
        ax.set_ylabel("speedup at 8 threads")

    handles = _size_handles() + [
        Line2D([], [], color="black", marker="*", ls="", ms=10, label="peak"),
        Line2D([], [], color="0.55", ls=":", lw=1, label="1 task/thread"),
    ]
    _outside_legend(
        fig,
        handles,
        ncol=5,
        title="RQ3 - effect of task granularity (bands = 95% CI of the median)",
    )
    _save(fig, path)


def fig_granularity_heatmap(tab_gran, size, path):
    """Heatmap Sp(granularidade x threads) para um tamanho, um painel por (algoritmo, versão)."""
    _style()
    sub = tab_gran[tab_gran.array_size == size]
    fig, axes = plt.subplots(2, 2, figsize=(10, 6.2), constrained_layout=True)
    vmax = float(sub.speedup.max())
    vmin = float(np.floor(sub.speedup.min()))
    im = None

    for ax, (algorithm, version) in zip(
        axes.flat, [(a, v) for a in ALGORITHMS for v in PARALLEL_VERSIONS]
    ):
        panel = sub[(sub.algorithm == algorithm) & (sub.version == version)]
        pivot = panel.pivot(
            index="threads", columns="granularidade", values="speedup"
        ).sort_index(ascending=True)
        grans = list(pivot.columns)
        im = ax.imshow(
            pivot.values,
            aspect="auto",
            cmap="viridis",
            vmin=vmin,
            vmax=vmax,
            origin="lower",
        )
        ax.set_xticks(range(len(grans)))
        ax.set_xticklabels([f"$2^{{{int(np.log2(g))}}}$" for g in grans], rotation=45, ha="right")
        ax.set_yticks(range(len(pivot.index)))
        ax.set_yticklabels([str(int(t)) for t in pivot.index])
        ax.set_xlabel("granularity")
        ax.set_ylabel("threads")
        ax.set_title(f"{algorithm} - {STRATEGY_LABEL[version]}")
        ax.grid(False)

        span = vmax - vmin
        for i in range(pivot.shape[0]):
            for j in range(pivot.shape[1]):
                value = pivot.values[i, j]
                if not np.isnan(value):
                    ax.text(
                        j,
                        i,
                        f"{value:.1f}",
                        ha="center",
                        va="center",
                        fontsize=7,
                        color="white" if value < vmin + 0.55 * span else "black",
                    )

    fig.colorbar(im, ax=axes, shrink=0.85, label="speedup")
    fig.suptitle(
        f"RQ3 - speedup vs granularity and threads ({_size_label(size)} elements)",
        fontsize=10,
    )
    _save(fig, path)
