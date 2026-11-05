import static algorithms.MergeSortSequential.mergeSort;
import static algorithms.QuickSortSequential.quickSort;

void main() {
    // Arrays de teste
    int[] arr1 = {38, 27, 43, 10};
    int[] arr2 = {20, 1, 39, 12, 38, 23};

    mergeSort(arr1, 0, arr1.length - 1);
    quickSort(arr2, 0, arr2.length - 1);

    for (int i : arr1) {
        System.out.println(i + " ");
    }
    System.out.println();

    for (int j : arr2) {
        System.out.println(j + " ");
    }
    System.out.println();
}
