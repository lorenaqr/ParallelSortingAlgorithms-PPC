package algorithms;

public class MergeSortMasterWorker {

    public static void sort(int[] array, int cutoff, MasterWorkerPool pool) throws InterruptedException {
        final int n = array.length;
        // se o array tiver menos de 2 elementos, não é necessário ordenar
        if (n < 2) {
            return;
        }

        final int chunk = Math.max(cutoff, 1);

        // Sort blocks in parallel (each block is sorted with the optimized
        // sequential merge sort, which uses a scratch buffer of the block size).
        for (int start = 0; start < n; start += chunk) {
            final int lo = start;
            final int hi = Math.min(start + chunk, n) - 1;
            pool.submit(() -> MergeSortSequential.mergeSort(array, lo, hi));
        }
        // Master (main thread) espera que todos os blocos sejam ordenados
        // isto é importante, porque nao podemos começar a ordenar os blocos enquanto
        // ainda existem workers a ordena-los.
        pool.awaitIdle();

        // Successive merge passes using two buffers (ping-pong).
        int[] src = array;
        int[] dst = new int[n]; // array auxiliar, onde vamos escrever os resultados dos merges

        // Fazer as varias fazes de merge
        // Determina o tamanho dos blocos que queremos combinar
        for (long width = chunk; width < n; width *= 2) {
            final int[] s = src;
            final int[] d = dst;

            // cria as tasks responsaveis por combinar esses blocos
            for (long left = 0; left < n; left += 2 * width) {
                final int l = (int) left;
                final int mid = (int) Math.min(left + width, n);
                final int r = (int) Math.min(left + 2 * width, n);
                pool.submit(() -> mergeRuns(s, d, l, mid, r));
            }
            pool.awaitIdle();

            int[] tmp = src;
            src = dst;
            dst = tmp;
        }

        // Se src for o array original, não precisamos de fazer nada.
        // Se src for o array auxiliar, copiamos o resultado para o array original.
        if (src != array) {
            System.arraycopy(src, 0, array, 0, n);
        }
    }

    /**
     *
     */
    private static void mergeRuns(int[] src, int[] dst, int left, int mid, int right) {
        // nao existe 2nd bloco
        if (mid >= right) {
            // copia o 1st bloco (src) para o dst
            System.arraycopy(src, left, dst, left, right - left);
            return;
        }

        // The two runs are already ordered -> just copy.
        if (src[mid - 1] <= src[mid]) {
            System.arraycopy(src, left, dst, left, right - left);
            return;
        }

        int i = left;
        int j = mid;
        int k = left;
        // é necessario combinar os blocos
        // i: percorre o 1st bloco
        // j: percorre o 2nd bloco
        // k: indica onde vamos escrever no array de destino (dst)
        while (i < mid && j < right) {
            dst[k++] = (src[i] <= src[j]) ? src[i++] : src[j++];
        }
        if (i < mid) {
            System.arraycopy(src, i, dst, k, mid - i);
        } else if (j < right) {
            System.arraycopy(src, j, dst, k, right - j);
        }
    }
}
