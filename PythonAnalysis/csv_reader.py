import os
import glob
import pandas as pd

path = 'ParallelSorting'
extension = 'csv'
os.chdir(path)
results = glob.glob('*.{}'.format(extension))
print(results)

result_data = pd.read_csv(results[0])
print(result_data)