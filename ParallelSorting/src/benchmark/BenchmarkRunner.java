package benchmark;

import utils.ArrayGenerator;

import java.io.IOException;

public class BenchmarkRunner {
    public enum Version {
        MERGESORT_SEQUENTIAL,
        MERGESORT_FORKJOIN,
        MERGESORT_MASTERWORKER,
        QUICKSORT_SEQUENTIAL,
        QUICKSORT_FORKJOIN,
        QUICKSORT_MASTERWORKER
    }

    private final int[] cutoffs;
    private final CSVWriter csv;

    public BenchmarkRunner(Version version, int[] cutoffs, CSVWriter csv){
        this.cutoffs = cutoffs;
        this.csv = csv;


    }

    public void run() throws IOException{
        int[] sizes = {
                32768,
                1048576,
                33554432
        };

        ArrayGenerator.Distribution[] distributions = {
                ArrayGenerator.Distribution.UNIFORM,
                ArrayGenerator.Distribution.GAUSSIAN,
                ArrayGenerator.Distribution.ZERO,
                ArrayGenerator.Distribution.BUCKET,
                ArrayGenerator.Distribution.SORTED,
                ArrayGenerator.Distribution.REVERSE_SORTED
        };

        long seed = 12345L;

        for(int size: sizes){

        }
    }
}
