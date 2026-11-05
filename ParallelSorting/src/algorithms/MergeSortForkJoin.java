package algorithms;

import java.util.Arrays;
import java.util.concurrent.RecursiveTask;

public class MergeSortForkJoin extends RecursiveTask<int[]> {
    private int[] arr;

    public MergeSortForkJoin(int[] arr){
        this.arr = arr;
    }

    @Override
    protected int[] compute(){
        if(arr.length <= 1){
            return arr;
        }

        int mid = arr.length / 2;
        int[] left = Arrays.copyOfRange(arr, 0, mid);
        int[] right = Arrays.copyOfRange(arr, mid, arr.length);

        MergeSortForkJoin leftTask = new MergeSortForkJoin(left);
        MergeSortForkJoin rightTask = new MergeSortForkJoin(right);
        leftTask.fork();
        rightTask.fork();

        return merge(leftTask.join(), rightTask.join());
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
