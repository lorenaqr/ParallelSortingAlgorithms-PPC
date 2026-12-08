from pathlib import Path

CSV_FOLDER = Path(__file__).parent.parent / "ParallelSorting"
CSV_FILENAME = "results_3-12.csv"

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

OUT_DIR = Path(__file__).resolve().parent / "graphs3-12"
OUT_DIR.mkdir(parents=True, exist_ok=True)