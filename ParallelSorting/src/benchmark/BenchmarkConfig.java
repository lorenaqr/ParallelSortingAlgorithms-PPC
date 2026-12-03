package benchmark;

public class BenchmarkConfig {
    private BenchmarkConfig(){}

    // WarmUp
    public static final int WARM_UP_RUNS = 10;
    public static final int[] WARM_UP_SIZES = {
            32768,      //2^15
            1048576     //2^20
    };

    // Real Tests
    public static final int[] ARRAY_SIZES = {
            32768,       // 2^15
//            65536,       // 2^16
//            131072,      // 2^17
//            262144,      // 2^18
//            524288,      // 2^19
            1048576,     // 2^20
//            2097152,     // 2^21
//            4194304,     // 2^22
//            8388608,     // 2^23
//            16777216,    // 2^24
            33554432     // 2^25
    };
    public static final int NUM_REPETITIONS = 30;
    public static final String MERGESORT = "MergeSort";
    public static final String QUICKSORT = "QuickSort";

    public static final String SEQUENTIAL = "Sequential";
    public static final String FORK_JOIN = "Fork/Join";
    public static final String MASTER_WORKER = "Master/Worker";

    public static final String DATA_TYPE_INT = "int";

    // Global
    public static final int[] NUMBER_OF_THREADS = {1, 2, 4, 8};
    public static final int[] CUTOFFS = {
            256,
            512,
            1024,
            2048,
            4096,
            8192,
            16384
    };
    public static final long SEED = 12345L;
    public static final String CSV_FILE_NAME = "finalResults.csv";
}
