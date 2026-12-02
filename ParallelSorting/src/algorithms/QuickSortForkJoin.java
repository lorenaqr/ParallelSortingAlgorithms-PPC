package algorithms;

import java.util.concurrent.RecursiveTask;

public class QuickSortForkJoin extends RecursiveTask<int[]> {

    private final int[] arr;
    private final int low;
    private final int high;
    private final int cutoff;

    public QuickSortForkJoin(int[] arr, int low, int high, int cutoff) {
        this.arr = arr;
        this.low = low;
        this.high = high;
        this.cutoff = cutoff;
    }

    @Override
    protected int[] compute() {
        if (low >= high) {
            return arr;
        }

        // Granularity reached -> sequential sort of the sub-range.
        if (high - low + 1 <= cutoff) {
            QuickSortSequential.quickSort(arr, low, high);
            return arr;
        }

        // Hoare partition: [low..q] and [q+1..high].
        int q = QuickSortSequential.partition(arr, low, high);

        QuickSortForkJoin left = new QuickSortForkJoin(arr, low, q, cutoff);
        QuickSortForkJoin right = new QuickSortForkJoin(arr, q + 1, high, cutoff);

        // Fork the left half and process the right half on this thread.
        // (Choosing the larger half dynamically was measured to hurt large
        // arrays: it creates an unbalanced steal order and a longer critical
        // path at 2^25.)
        left.fork();
        right.compute();
        left.join();

        return arr;
    }
}
