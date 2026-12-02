from pathlib import Path

CSV_FOLDER = Path(__file__).parent.parent / "ParallelSorting"
CSV_FILENAME = "resultados3ComInsertionSort.py"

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

OUT_DIR = Path(__file__).resolve().parent / "graphs3"
OUT_DIR.mkdir(parents=True, exist_ok=True)