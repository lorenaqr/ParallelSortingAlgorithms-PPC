package algorithms;

import java.util.ArrayDeque;
import java.util.Queue;

public class QuickSortMasterWorker {

    public static void sort(int[] arr, int cutoff, MasterWorkerPool pool) throws InterruptedException {
        if (arr.length < 2) {
            return;
        }

        pool.submit(() -> processPartition(arr, 0, arr.length - 1, cutoff, pool));
        pool.awaitIdle();
    }

    private static void processPartition(int[] arr, int low, int high, int cutoff, MasterWorkerPool pool) {
        while(low < high){
            int size = high - low + 1;

            if(size <= cutoff){
                int finalLow = low;
                int finalHigh = high;
                pool.submit(() -> QuickSortSequential.quickSort(arr, finalLow, finalHigh));
                return;
            }

            int p = QuickSortSequential.partition(arr, low, high);

            int leftLow = low;
            int leftHigh = p;

            int rightLow = p + 1;
            int rightHigh = high;

            int leftSize = leftHigh - leftLow + 1;
            int rightSize = rightHigh - rightLow + 1;

            // Distribui a maior partição para outro worker.
            if (leftSize >= rightSize) {

                if (leftLow < leftHigh) {
                    pool.submit(() ->
                            processPartition(
                                    arr, leftLow, leftHigh, cutoff, pool
                            )
                    );
                }

                // Continua a processar a menor partição.
                high = rightHigh;
                low = rightLow;

            } else {

                if (rightLow < rightHigh) {
                    pool.submit(() ->
                            processPartition(
                                    arr, rightLow, rightHigh, cutoff, pool
                            )
                    );
                }

                // Continua a processar a menor partição.
                high = leftHigh;
                low = leftLow;
            }
        }
    }
}
