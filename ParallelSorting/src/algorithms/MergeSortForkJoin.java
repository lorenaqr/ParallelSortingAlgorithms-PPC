package algorithms;

import java.util.Arrays;
import java.util.concurrent.ForkJoinTask;
import java.util.concurrent.RecursiveTask;

public class MergeSortForkJoin extends RecursiveTask<int[]> {
    private final int[] arr;
    private final int cutoff;

    public MergeSortForkJoin(int[] arr, int cutoff){
        this.arr = arr;
        this.cutoff = cutoff;
    }

    @Override
    protected int[] compute(){
        // Executar sequencialmente
        if(arr.length <= cutoff){
            MergeSortSequential.mergeSort(arr, 0, arr.length - 1);
            return arr;
        }

        int mid = arr.length / 2;

        int[] left = Arrays.copyOfRange(arr, 0, mid);
        int[] right = Arrays.copyOfRange(arr, mid, arr.length);

        MergeSortForkJoin leftTask = new MergeSortForkJoin(left, cutoff);
        MergeSortForkJoin rightTask = new MergeSortForkJoin(right, cutoff);

        leftTask.fork();

        int[] rightResult = rightTask.compute();
        int[] leftResult = leftTask.join();

        return merge(leftResult, rightResult);
    }

    private int[] merge(int[] left, int[] right){
        int leftPointer = 0;
        int rightPointer = 0;
        int resultIndex = 0;

        while(leftPointer < left.length && rightPointer < right.length){
            if(left[leftPointer] <= right[rightPointer]){
                arr[resultIndex++] = left[leftPointer++];
            } else{
                arr[resultIndex++] = right[rightPointer++];
            }
        }

        while(leftPointer < left.length){
            arr[resultIndex++] = left[leftPointer++];
        }

        while(rightPointer < right.length){
            arr[resultIndex++] = right[rightPointer++];
        }

        return arr;
    }
}
