import pandas as pd
from pathlib import Path

def csv_reader():
    csv_folder = Path(__file__).parent.parent / 'ParallelSorting'
    csv_files = list(csv_folder.glob("*.csv"))

    if not csv_files:
        raise FileNotFoundError("No CSV files bound in ParallelSorting")
    
    result_data = pd.read_csv(csv_files[0])
    print(result_data)
    return result_data