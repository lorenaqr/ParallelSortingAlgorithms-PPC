package algorithms;

public class QuickSortSequential {

    /**
     * 2nd. Escolher o pivot, atraves de Median-of-Three.
     * Tudo o que tiver 1 idx antes do pivot tem de ser menor que ele.
     *
     * @param arr: array que será ordenado
     * @param low: idx[low] --> idx do 1st elemento
     * @param high: idx[hight] --> idx do last elemento
     *
     */
    static int partition(int[] arr, int low, int high) {
        // calcula o idx do meio
        int mid = low + ((high - low) >>> 1);

        // Sorts arr[low], arr[mid], arr[high] -> the pivot (arr[mid]) is the median
        if (arr[mid] < arr[low]) swap(arr, mid, low);
        if (arr[high] < arr[low]) swap(arr, high, low);
        if (arr[high] < arr[mid]) swap(arr, high, mid);

        // pivot é o elemento do meio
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

    /**
     * 3th. Troca 2 elementos de 2 dados idxs
     *
     */
    static void swap(int[] arr, int i, int j) {
        int temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }

    /**
     * 1st.
     *
     * @param arr: array que será ordenado
     * @param low: idx[low] --> idx do 1st elemento
     * @param high: idx[hight] --> idx do last elemento
     *
     */
    public static void quickSort(int[] arr, int low, int high) {
        // Recurse only on the SMALLER side and loop on the larger one:
        // guarantees O(log n) stack depth even for bad partitions.
        while (low < high) {
            int p = partition(arr, low, high);

            // efetuamos a recursão para a metade menor
            // metade left é menor que a metade right
            if (p - low < high - p) {
                quickSort(arr, low, p);
                low = p + 1;
            } else {    // metade right é menor que a metade left
                quickSort(arr, p + 1, high);
                high = p;
            }
        }
    }
}
