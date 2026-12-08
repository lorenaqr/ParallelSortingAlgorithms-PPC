import static algorithms.MergeSortSequential.mergeSort;
import static algorithms.QuickSortSequential.quickSort;

import algorithms.*;
import benchmark.BenchmarkConfig;
import benchmark.CSVWriter;
import utils.ArrayGenerator;

import java.io.IOException;
import java.util.concurrent.ForkJoinPool;


void main() {
    // Always warm up before measuring: otherwise the JIT spends the first
    // repetitions compiling the sort methods and the results are biased.
    warmUp();

    try (CSVWriter csv = new CSVWriter(BenchmarkConfig.CSV_FILE_NAME)) {
        // Repeats 30times
        for (int i = 0; i < BenchmarkConfig.NUM_REPETITIONS; i++) {
            for(int size: BenchmarkConfig.ARRAY_SIZES) {
                int[] granularities = BenchmarkConfig.MAP_ARRAY_SIZES_GRANULARITY.get(size);
                ArrayGenerator.Distribution d = ArrayGenerator.Distribution.UNIFORM;
                // ----------------- Sequential ------------------------
                int[] originalArray = ArrayGenerator.generateIntArray(size, d, BenchmarkConfig.SEED);

                // ------------ MergeSort  -------------------
                int[] mergeArray = originalArray.clone();

                long startMergeSequential = System.nanoTime();
                mergeSort(mergeArray, 0, mergeArray.length - 1);
                long mergeSequentialTime = System.nanoTime() - startMergeSequential;

                csv.writeResult(
                        i + 1,
                        BenchmarkConfig.MERGESORT,
                        BenchmarkConfig.SEQUENTIAL,
                        size,
                        d.getLabel(),
                        0,
                        1,
                        mergeSequentialTime
                );

                // ------------ QuickSort  -------------------
                int[] quickArray = originalArray.clone();

                long startQuickSequential = System.nanoTime();
                quickSort(quickArray, 0, quickArray.length - 1);
                long quickSequentialTime = System.nanoTime() - startQuickSequential;

                csv.writeResult(
                        i + 1,
                        BenchmarkConfig.QUICKSORT,
                        BenchmarkConfig.SEQUENTIAL,
                        size,
                        d.getLabel(),
                        0,
                        1,
                        quickSequentialTime
                );

                // ---------------- Fork/Join ----------------------
                for (int numThread : BenchmarkConfig.NUMBER_OF_THREADS) {
                    ForkJoinPool pool = new ForkJoinPool(numThread);
                    try {
                        for (int cutoff : granularities) {
                            // ------------ MergeSort -------------------
                            int[] mergeArray2 = originalArray.clone();

                            long startMergeForkJoin = System.nanoTime();
                            pool.invoke(new MergeSortForkJoin(mergeArray2, cutoff));
                            long mergeForkJoinTime = System.nanoTime() - startMergeForkJoin;

                            csv.writeResult(
                                    i + 1,
                                    BenchmarkConfig.MERGESORT,
                                    BenchmarkConfig.FORK_JOIN,
                                    size,
                                    d.getLabel(),
                                    cutoff,
                                    numThread,
                                    mergeForkJoinTime
                            );

                            // ------------ QuickSort -------------------
                            int[] quickArray2 = originalArray.clone();

                            long startQuickForkJoin = System.nanoTime();
                            pool.invoke(new QuickSortForkJoin(quickArray2, 0, quickArray2.length - 1, cutoff));
                            long quickForkJoinTime = System.nanoTime() - startQuickForkJoin;

                            csv.writeResult(
                                    i + 1,
                                    BenchmarkConfig.QUICKSORT,
                                    BenchmarkConfig.FORK_JOIN,
                                    size,
                                    d.getLabel(),
                                    cutoff,
                                    numThread,
                                    quickForkJoinTime
                            );
                        }
                    } finally {
                        pool.shutdown();
                    }
                    // ---------- Master/Worker ----------------------
                    try (MasterWorkerPool mwPool = new MasterWorkerPool(numThread)) {
                        for (int cutoff : granularities) {
                            // ------------ MergeSort -------------------
                            int[] mergeArray3 = originalArray.clone();

                            long startMergeMW = System.nanoTime();
                            MergeSortMasterWorker.sort(mergeArray3, cutoff, mwPool);
                            long mergeMWTime = System.nanoTime() - startMergeMW;

                            csv.writeResult(
                                    i + 1,
                                    BenchmarkConfig.MERGESORT,
                                    BenchmarkConfig.MASTER_WORKER,
                                    size,
                                    d.getLabel(),
                                    cutoff,
                                    numThread,
                                    mergeMWTime
                            );

                            // ------------ QuickSort -------------------
                            int[] quickArray3 = originalArray.clone();

                            long startQuickMW = System.nanoTime();
                            QuickSortMasterWorker.sort(quickArray3, cutoff, mwPool);
                            long quickMWTime = System.nanoTime() - startQuickMW;

                            csv.writeResult(
                                    i + 1,
                                    BenchmarkConfig.QUICKSORT,
                                    BenchmarkConfig.MASTER_WORKER,
                                    size,
                                    d.getLabel(),
                                    cutoff,
                                    numThread,
                                    quickMWTime
                            );
                        }
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        }
    } catch (IOException e) {
        e.printStackTrace();
    }
}

private static void warmUp(){
    System.out.println("A iniciar warm-up...");

    for(int size: BenchmarkConfig.WARM_UP_SIZES){
        int[] originalArray = ArrayGenerator.generateIntArray(size, ArrayGenerator.Distribution.UNIFORM, BenchmarkConfig.SEED);
        System.out.println("Gerei o array inicial... " + size);

        // Sequential Algorithms
        for(int i = 0; i < BenchmarkConfig.WARM_UP_RUNS; i++){
            int[] mergeArray = originalArray.clone();
            mergeSort(mergeArray, 0, mergeArray.length - 1);

            int[] quickArray = originalArray.clone();
            quickSort(quickArray, 0, quickArray.length - 1);
        }
        System.out.println("Passei testes sequenciais... " + size);

        // Fork/Join Algorithms
        for(int threads: BenchmarkConfig.NUMBER_OF_THREADS){
            ForkJoinPool pool = new ForkJoinPool(threads);

            try{
                for(int cutoff: BenchmarkConfig.GRANULARITY15){
                    for(int i = 0; i < BenchmarkConfig.WARM_UP_RUNS; i++){
                        int[] mergeArray2 = originalArray.clone();
                        pool.invoke(new MergeSortForkJoin(mergeArray2, cutoff));

                        int[] quickArray2 = originalArray.clone();
                        pool.invoke(new QuickSortForkJoin(quickArray2, 0, quickArray2.length - 1, cutoff));
                    }
                }
                System.out.println("Passei os testes paralelos com Fork/Join... " + size);
            } finally {
                pool.shutdown();
                System.out.println("Fechei a pool... " + size);
            }

            try(MasterWorkerPool mwPool = new MasterWorkerPool(threads)) {
                for (int cutoff : BenchmarkConfig.GRANULARITY15) {
                    for (int i = 0; i < BenchmarkConfig.WARM_UP_RUNS; i++) {
                        // ------------ MergeSort -------------------
                        int[] mergeArray3 = originalArray.clone();
                        MergeSortMasterWorker.sort(mergeArray3, cutoff, mwPool);

                        // ------------ QuickSort -------------------
                        int[] quickArray3 = originalArray.clone();
                        QuickSortMasterWorker.sort(quickArray3, cutoff, mwPool);
                    }
                }
                System.out.println("Passei os testes paralelos com Master/Worker... " + size);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }
    System.out.println("Warm-up concluído!");
}
