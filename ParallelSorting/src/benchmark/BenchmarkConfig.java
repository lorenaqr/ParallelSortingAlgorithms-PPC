package benchmark;

import java.util.Map;

public class BenchmarkConfig {
    private BenchmarkConfig(){}

    // WarmUp
    public static final int WARM_UP_RUNS = 10;
    public static final int[] WARM_UP_SIZES = {
            32768,      //2^15
            1048576     //2^20
    };

    public static final int[] ARRAY_SIZES = {
            32768,       // 2^15
            1048576,     // 2^20
            33554432     // 2^25
    };

    public static final int NUM_REPETITIONS = 30;
    public static final String MERGESORT = "MergeSort";
    public static final String QUICKSORT = "QuickSort";

    public static final String SEQUENTIAL = "Sequential";
    public static final String FORK_JOIN = "Fork/Join";
    public static final String MASTER_WORKER = "Master/Worker";

    // Global
    public static final int[] NUMBER_OF_THREADS = {1, 2, 4, 8};
    public static final int[] GRANULARITY15 = {
            256,    //2^15 / 128 (2^7)
            512,    //2^15 / 64 (2^6)
            1024,   //2^15 / 32 (2^5)
            2048,   //2^15 / 16 (2^4)
            4096,   //2^15 / 8  (2^3)
            8192,   //2^15 / 4  (2^2)
            16384   //2^15 / 2  (2^1)
    };
    public static final int[] GRANULARITY20 = {
            8192,    //2^20 / 128 (2^7)
            16384,    //2^20 / 64 (2^6)
            32768,   //2^20 / 32 (2^5)
            65536,   //2^20 / 16 (2^4)
            131072,   //2^20 / 8  (2^3)
            262144,   //2^20 / 4  (2^2)
            524288   //2^20 / 2  (2^1)
    };
    public static final int[] GRANULARITY25 = {
            65536,     //2^25 / 512 (2^9)
            131072,    //2^25 / 256 (2^8)
            262144,    //2^25 / 128 (2^7)
            524288,    //2^25 / 64 (2^6)
            1048576,   //2^25 / 32 (2^5)
            2097152,   //2^25 / 16 (2^4)
            4194304,   //2^15 / 8  (2^3)
    };

    public static final Map<Integer, int[]> MAP_ARRAY_SIZES_GRANULARITY = Map.of(
            32768, GRANULARITY15,
            1048576, GRANULARITY20,
            33554432, GRANULARITY25
    );

    public static final long SEED = 12345L;
    public static final String CSV_FILE_NAME = "results.csv";
}
