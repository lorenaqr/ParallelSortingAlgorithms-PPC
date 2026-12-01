package algorithms;

public class QuickSortMasterWorker {

    public static void sort(int[] arr, int cutoff, MasterWorkerPool pool) throws InterruptedException {
        if (arr.length < 2) return;
        pool.submit(new QuickSortTask(arr, 0, arr.length - 1, cutoff, pool));
        pool.awaitIdle();
    }

    private static class QuickSortTask implements Runnable {
        private final int[] arr;
        private final int low, high, cutoff;
        private final MasterWorkerPool pool;

        QuickSortTask(int[] arr, int low, int high, int cutoff, MasterWorkerPool pool) {
            this.arr = arr;
            this.low = low;
            this.high = high;
            this.cutoff = cutoff;
            this.pool = pool;
        }

        @Override
        public void run() {
            int lo = low, hi = high;
            while (lo < hi) {
                if (hi - lo + 1 <= cutoff) {
                    QuickSortSequential.quickSort(arr, lo, hi);
                    return;
                }
                int p = QuickSortSequential.partition(arr, lo, hi);
                pool.submit(new QuickSortTask(arr, lo, p, cutoff, pool));     // esquerda [lo..p] -> fila
                lo = p + 1;                                                    // direita [p+1..hi] -> este worker
            }
        }
    }
}
