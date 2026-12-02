package algorithms;

import java.util.concurrent.RecursiveTask;

public class MergeSortForkJoin extends RecursiveTask<int[]> {

    private final int[] arr;
    private final int lo;
    private final int hi;
    private final int[] aux;
    private final int cutoff;

    /**
     * Public entry point kept compatible with the benchmark/tests: sorts the
     * whole array. One auxiliary buffer is allocated for the whole sort and
     * shared by every task (no more Arrays.copyOfRange at every node).
     */
    public MergeSortForkJoin(int[] arr, int cutoff) {
        this(arr, 0, arr.length - 1, new int[arr.length], cutoff);
    }

    private MergeSortForkJoin(int[] arr, int lo, int hi, int[] aux, int cutoff) {
        this.arr = arr;
        this.lo = lo;
        this.hi = hi;
        this.aux = aux;
        this.cutoff = cutoff;
    }

    @Override
    protected int[] compute() {
        if (lo >= hi) {
            return arr;
        }

        if (hi - lo + 1 <= cutoff) {
            MergeSortSequential.mergeSortShared(arr, lo, hi, aux);
            return arr;
        }

        int mid = lo + (hi - lo) / 2;

        MergeSortForkJoin left = new MergeSortForkJoin(arr, lo, mid, aux, cutoff);
        MergeSortForkJoin right = new MergeSortForkJoin(arr, mid + 1, hi, aux, cutoff);

        // Fork the left half and process the right half on this thread. Both
        // halves write to disjoint ranges of the same array and aux buffer.
        left.fork();
        right.compute();
        left.join();

        MergeSortSequential.mergeShared(arr, lo, mid, hi, aux);
        return arr;
    }
}
