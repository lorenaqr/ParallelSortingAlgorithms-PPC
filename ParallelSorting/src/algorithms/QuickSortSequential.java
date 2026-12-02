package algorithms;

public class QuickSortSequential {

    static int partition(int[] arr, int low, int high) {
        int mid = low + ((high - low) >>> 1);

        // Sorts arr[low], arr[mid], arr[high] -> the pivot (arr[mid]) is the median
        if (arr[mid] < arr[low]) swap(arr, mid, low);
        if (arr[high] < arr[low]) swap(arr, high, low);
        if (arr[high] < arr[mid]) swap(arr, high, mid);

        int pivot = arr[mid];

        int i = low - 1;
        int j = high + 1;

        while (true) {
            do { i++; } while (arr[i] < pivot);
            do { j--; } while (arr[j] > pivot);

            if (i >= j) {
                return j;
            }
            swap(arr, i, j);
        }
    }

    static void swap(int[] arr, int i, int j) {
        int temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }

    public static void quickSort(int[] arr, int low, int high) {
        // Recurse only on the SMALLER side and loop on the larger one:
        // guarantees O(log n) stack depth even for bad partitions.
        while (low < high) {
            int p = partition(arr, low, high);

            if (p - low < high - p) {
                quickSort(arr, low, p);
                low = p + 1;
            } else {
                quickSort(arr, p + 1, high);
                high = p;
            }
        }
    }
}
