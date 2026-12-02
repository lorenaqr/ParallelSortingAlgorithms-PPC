import pandas as pd
from pathlib import Path
from utils import *


def csv_reader(filename=CSV_FILENAME):
    """
    Carrega um CSV da pasta ParallelSorting.

    Por omissão lê o resultados.csv original. Passar
    csv_reader("resultados_optimized.csv") para analisar a versão otimizada.
    """
    csv_path = CSV_FOLDER / filename

    if not csv_path.exists():
        csv_files = sorted(CSV_FOLDER.glob("*.csv"))
        if not csv_files:
            raise FileNotFoundError("No CSV files found in ParallelSorting")
        csv_path = csv_files[0]
        print(f"{filename} não encontrado; a usar {csv_path.name}")

    result_data = pd.read_csv(csv_path)
    print(f"A ler {csv_path} ({len(result_data)} linhas)")
    return result_data