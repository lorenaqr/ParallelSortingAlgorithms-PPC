package algorithms;

public class MergeSortMasterWorker {

    public static void sort(int[] array, int cutoff, MasterWorkerPool pool) throws InterruptedException {
        final int n = array.length;
        if (n < 2) {
            return;
        }

        final int chunk = Math.max(cutoff, 1);

        // Sort blocks in parallel (each block is sorted with the optimized
        // sequential merge sort, which uses a scratch buffer of the block size).
        for (int start = 0; start < n; start += chunk) {
            final int lo = start;
            final int hi = Math.min(start + chunk, n) - 1;
            pool.submit(() -> MergeSortSequential.mergeSort(array, lo, hi));
        }
        pool.awaitIdle();

        // Successive merge passes using two buffers (ping-pong).
        int[] src = array;
        int[] dst = new int[n];

        for (long width = chunk; width < n; width *= 2) {
            final int[] s = src;
            final int[] d = dst;

            for (long left = 0; left < n; left += 2 * width) {
                final int l = (int) left;
                final int mid = (int) Math.min(left + width, n);
                final int r = (int) Math.min(left + 2 * width, n);
                pool.submit(() -> mergeRuns(s, d, l, mid, r));
            }
            pool.awaitIdle();

            int[] tmp = src;
            src = dst;
            dst = tmp;
        }

        if (src != array) {
            System.arraycopy(src, 0, array, 0, n);
        }
    }

    private static void mergeRuns(int[] src, int[] dst, int left, int mid, int right) {
        if (mid >= right) {
            System.arraycopy(src, left, dst, left, right - left);
            return;
        }

        // The two runs are already ordered -> just copy.
        if (src[mid - 1] <= src[mid]) {
            System.arraycopy(src, left, dst, left, right - left);
            return;
        }

        int i = left, j = mid, k = left;
        while (i < mid && j < right) {
            dst[k++] = (src[i] <= src[j]) ? src[i++] : src[j++];
        }
        if (i < mid) {
            System.arraycopy(src, i, dst, k, mid - i);
        } else if (j < right) {
            System.arraycopy(src, j, dst, k, right - j);
        }
    }
}
