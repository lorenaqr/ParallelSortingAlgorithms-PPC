package algorithms;

import java.util.concurrent.RecursiveTask;

public class QuickSortForkJoin extends RecursiveTask<int[]> {
    private final int[] arr;
    private final int low;
    private final int high;
    private final int cutoff;

    public QuickSortForkJoin(int[] arr, int low, int high, int cutoff){
        this.arr = arr;
        this.low = low;
        this.high = high;
        this.cutoff = cutoff;
    }

    @Override
    protected int[] compute(){
        if (low >= high){
            return arr;
        }

        // Atingiu a granularidade -> passa a sequencial
        if(high - low + 1 <= cutoff){
            QuickSortSequential.quickSort(arr, low, high);
            return arr;
        }

        // Partição de Hoare: as metades são [low..q] e [q+1..high]
        int q = QuickSortSequential.partition(arr, low, high);

        QuickSortForkJoin leftTask = new QuickSortForkJoin(arr, low, q, cutoff);
        QuickSortForkJoin rightTask = new QuickSortForkJoin(arr, q + 1, high, cutoff);

        leftTask.fork();
        rightTask.compute();
        leftTask.join();

        return arr;
    }
}
