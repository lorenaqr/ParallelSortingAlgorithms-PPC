package algorithms;

import java.util.concurrent.RecursiveTask;

public class QuickSortForkJoin extends RecursiveTask<int[]> {
    private int[] arr;
    private int low;
    private int high;

    public QuickSortForkJoin(int[] arr, int low, int high){
        this.arr = arr;
        this.low = low;
        this.high = high;
    }

    @Override
    protected int[] compute(){
        if (low >= high){
            return arr;
        }

        int q = partition(arr, low, high);

        QuickSortForkJoin leftTask = new QuickSortForkJoin(arr, low, q - 1);
        QuickSortForkJoin rightTask = new QuickSortForkJoin(arr, q + 1, high);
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
