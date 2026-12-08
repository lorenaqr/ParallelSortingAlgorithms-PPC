from pathlib import Path

CSV_FOLDER = Path(__file__).parent.parent / "ParallelSorting"
CSV_FILENAME = "results_7-12.csv"

ALGORITHMS = ["MergeSort", "QuickSort"]
VERSIONS = ["Sequential", "Fork/Join", "Master/Worker"]
DISTRIBUTIONS = ["Uniform", "Gaussian", "Zero", "Bucket", "Sorted", "Reverse_sorted"]
THREADS = [1, 2, 4, 8]
COLORS = {
    "MergeSort": "#1f77b4",
    "QuickSort": "#ff7f0e",
    "Fork/Join": "#2ca02c",
    "Master/Worker": "#9467bd"
}

ARRAY_SIZES ={"32768": "2^15", "1048576": "2^20", "33554432": "2^25"}

OUT_DIR = Path(__file__).resolve().parent / "graphs"
OUT_DIR.mkdir(parents=True, exist_ok=True)

# ---------------------------------------------------------------------------
# Constantes usadas pela análise (metrics.py / plots.py)
# ---------------------------------------------------------------------------

# Único conjunto de dados usado na análise:
#   results_7-12.csv -> grelha de granularidade adequada a cada tamanho, só Uniform
CSV_MAIN = "results_7-12.csv"

PARALLEL_VERSIONS = ["Fork/Join", "Master/Worker"]
SEQ_VERSION = "Sequential"

# Rótulos das duas estratégias comparadas na RQ2
STRATEGY_LABEL = {
    "Fork/Join": "A (Fork/Join)",
    "Master/Worker": "B (Master/Worker)"
}

# ARRAY_SIZES está indexado por string (vem do CSV antigo); esta versão por inteiro
SIZE_LABEL = {int(size): label for size, label in ARRAY_SIZES.items()}
SIZE_COLORS = {
    32768: "#4c72b0",
    1048576: "#dd8452",
    33554432: "#55a868"
}

# Número de núcleos usados nos benchmarks (Sp ideal = N)
N_THREADS = max(THREADS)

# Granularidade de afinação: o melhor valor por (algoritmo, versão, tamanho) é
# escolhido para N threads (o cenário em estudo na RQ1/RQ2). A mesma
# granularidade é usada em todas as contagens de threads, para que as curvas
# Sp vs threads não misturem granularidades diferente ponto a ponto.
TUNING_THREADS = (N_THREADS,)

TABLES_DIR = OUT_DIR / "tabelas"
TABLES_DIR.mkdir(parents=True, exist_ok=True)

DPI = 150
BOOTSTRAP_SAMPLES = 10_000
BOOTSTRAP_SEED = 12345