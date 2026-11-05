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

        int q = partition(arr, low, high);

        QuickSortForkJoin leftTask = new QuickSortForkJoin(arr, low, q - 1, cutoff);
        QuickSortForkJoin rightTask = new QuickSortForkJoin(arr, q + 1, high, cutoff);

        leftTask.fork();
        rightTask.compute();
        leftTask.join();

        return arr;
    }

    private static int partition(int[] arr, int low, int high){
        int pivot = arr[high];
        int i = low - 1;

        for(int j = low; j <= high - 1; j++){
            if(arr[j] <= pivot){
                i = i + 1;
                swap(arr, i, j);
            }
        }

        swap(arr, i + 1, high);
        return i + 1;
    }

    private static void swap(int[] arr, int i, int j){
        int temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }


}
