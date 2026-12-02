package algorithms;

public class MergeSortSequential {

    /**
     * Public entry point. Allocates one scratch buffer of the size of the range
     * being sorted (O(n) extra space for a full-array call) instead of
     * allocating two new arrays on every merge (which was O(n log n)).
     */
    public static void mergeSort(int[] array, int left, int right) {
        if (left >= right) {
            return;
        }
        int[] aux = new int[right - left + 1];
        mergeSort(array, left, right, aux, left);
    }

    /**
     * Entry point used by the Fork/Join version. The scratch buffer is shared by
     * all tasks of the same top-level sort and indexed with absolute positions
     * (aux[i] holds array[i]). Sibling tasks work on disjoint ranges, so sharing
     * the buffer is safe once the parent joins its children before merging.
     */
    static void mergeSortShared(int[] array, int left, int right, int[] aux) {
        mergeSort(array, left, right, aux, 0);
    }

    /**
     * @param shift aux index that corresponds to array[left]
     *              (i.e. aux[i - shift] == array[i]).
     */
    private static void mergeSort(int[] array, int left, int right, int[] aux, int shift) {
        if (left >= right) {
            return;
        }

        int middle = left + (right - left) / 2;
        mergeSort(array, left, middle, aux, shift);
        mergeSort(array, middle + 1, right, aux, shift);
        merge(array, left, middle, right, aux, shift);
    }

    /**
     * Merge used by the Fork/Join version (shared, absolute-indexed buffer).
     */
    static void mergeShared(int[] array, int left, int middle, int right, int[] aux) {
        merge(array, left, middle, right, aux, 0);
    }

    private static void merge(int[] array, int left, int middle, int right, int[] aux, int shift) {
        // Already ordered: nothing to merge. This makes sorted inputs much cheaper.
        if (array[middle] <= array[middle + 1]) {
            return;
        }

        int length = right - left + 1;
        System.arraycopy(array, left, aux, left - shift, length);

        int i = left - shift;          // first element of the left run
        int mid = middle - shift;      // last element of the left run
        int j = mid + 1;               // first element of the right run
        int end = right - shift;       // last element of the right run
        int k = left;

        while (i <= mid && j <= end) {
            array[k++] = (aux[i] <= aux[j]) ? aux[i++] : aux[j++];
        }
        if (i <= mid) {
            System.arraycopy(aux, i, array, k, mid - i + 1);
        } else if (j <= end) {
            System.arraycopy(aux, j, array, k, end - j + 1);
        }
    }
}
