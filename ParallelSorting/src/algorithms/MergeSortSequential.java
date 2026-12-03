package algorithms;

public class MergeSortSequential {

    /**
     * Public entry point. Allocates one scratch buffer of the size of the range
     * being sorted (O(n) extra space for a full-array call) instead of
     * allocating two new arrays on every merge (which was O(n log n)).
     *
     * int[] array: array que vai ser ordenado
     * int left: idx do valor à esquerda
     * int right: idx do valor à direita
     *
     * 1st.
     */
    public static void mergeSort(int[] array, int left, int right) {
        if (left >= right) {
            return;
        }
        // array auxiliar, com o idx[right] - idx[left] + 1
        // 1st: idx[left] == 0 e idx[right] == (array.lenght - 1)
        int[] aux = new int[right - left + 1];
        // método responsável pela recursividade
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
     * Objetivo: dividir o array em 2 metades até cada parte ter apenas um elemento
     *
     * @param array: array que vai ordenar
     * @param left: idx[left]
     * @param right: idx[right]
     * @param aux: array auxiliar
     * @param shift: auxiliar idx[left] inicial
     *
     * 2nd.
     */
    private static void mergeSort(int[] array, int left, int right, int[] aux, int shift) {
        // se o idx[left] == idx[right], significa que temos apenas 1 elemento
        if (left >= right) {
            return;
        }

        // encontrar o meio
        int middle = left + (right - left) / 2;

        // 2 chamadas recursivas
        // 1st: inicio -> meio
        mergeSort(array, left, middle, aux, shift);
        // 2nd: meio -> fim
        mergeSort(array, middle + 1, right, aux, shift);

        // ordena os elementos
        merge(array, left, middle, right, aux, shift);
    }

    /**
     * Merge used by the Fork/Join version (shared, absolute-indexed buffer).
     */
    static void mergeShared(int[] array, int left, int middle, int right, int[] aux) {
        merge(array, left, middle, right, aux, 0);
    }

    /**
     * Ordena os elementos
     *
     * @param array: array que será ordenado
     * @param left: idx[left]
     * @param middle: idx[middle]
     * @param right: idx[right]
     * @param aux: array auxiliar
     * @param shift: idx[middle]
     *
     */
    private static void merge(int[] array, int left, int middle, int right, int[] aux, int shift) {
        // Already ordered: nothing to merge. This makes sorted inputs much cheaper.
        // always 2 elements array ???
        if (array[middle] <= array[middle + 1]) {
            return;
        }

        int length = right - left + 1;
        System.arraycopy(array, left, aux, left - shift, length);

        int i = left - shift;          // first element of the left run
        int mid = middle - shift;      // last element of the left run
        int j = mid + 1;               // first element of the right run
        int end = right - shift;       // last element of the right run
        int k = left;                  // idx onde vamos escrever no array original

        // enquanto o idx[1st elemento] da left for menor/igual ao idx[ultimo elemento] da left
        // &
        // enquanto o idx[1st elemento] da right for menor/igual ao idx[ultimo elemento] da right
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
