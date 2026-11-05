import static algorithms.MergeSortSequential.mergeSort;
import static algorithms.QuickSortSequential.quickSort;
import algorithms.MergeSortForkJoin;
import algorithms.QuickSortForkJoin;

void main() {
    // Arrays de teste
//    int[] arr1 = {38, 27, 43, 10};
//    int[] arr2 = {20, 1, 39, 12, 38, 23};
//
//    mergeSort(arr1, 0, arr1.length - 1);
//    quickSort(arr2, 0, arr2.length - 1);
//
//    for (int i : arr1) {
//        System.out.println(i + " ");
//    }
//    System.out.println();
//
//    for (int j : arr2) {
//        System.out.println(j + " ");
//    }
//    System.out.println();

    int[] arr = {-2, -3, -5, 1, 4, 2, 4, 2, 5, 7, 71, 3, 2, 3, 77, 89, 23, 447, 113, 287, 1, 3, 56, 389, 364, 90, 9999};
    ForkJoinPool forkJoinPool = new ForkJoinPool();
    //int[] sortedArr = forkJoinPool.invoke(new MergeSortForkJoin(arr));
    int[] sortedArr = forkJoinPool.invoke(new QuickSortForkJoin(arr, 0, arr.length - 1));
    System.out.println(Arrays.toString(sortedArr));
    forkJoinPool.shutdown();

}
