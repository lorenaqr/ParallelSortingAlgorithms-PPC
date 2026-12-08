from csv_reader import csv_reader
from speedUp import *
from bestCutoff import *

def main():
    df = csv_reader()

    plot_best_cutoff(df)
    get_best_cutoff(df)

    plot_speedup(df)



if __name__ == "__main__":
    main()