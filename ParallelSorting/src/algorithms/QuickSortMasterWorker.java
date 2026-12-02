package algorithms;

/**
 * QuickSort paralelo (master/worker).
 *
 * O master coloca na fila a tarefa inicial (o array todo). Cada worker, ao
 * receber uma tarefa [low, high]:
 *   - se o tamanho <= cutoff: ordena sequencialmente;
 *   - caso contrário: faz a partição, coloca a MAIOR metade na fila como nova
 *     tarefa e continua ele próprio com a MENOR metade.
 *
 * Colocar a maior metade na fila mantém os outros workers ocupados mesmo
 * quando as partições são desequilibradas; continuar com a menor metade evita
 * que este worker fique preso num bloco enorme enquanto os restantes estão
 * parados.
 *
 * O master espera em awaitIdle() até não haver tarefas pendentes. As poison
 * pills são enviadas quando a pool é fechada (close()).
 */
public class QuickSortMasterWorker {

    public static void sort(int[] arr, int cutoff, MasterWorkerPool pool) throws InterruptedException {
        if (arr.length < 2) return;
        pool.submit(new QuickSortTask(arr, 0, arr.length - 1, cutoff, pool));
        pool.awaitIdle();
    }

    private static class QuickSortTask implements Runnable {
        private final int[] arr;
        private final int low, high, cutoff;
        private final MasterWorkerPool pool;

        QuickSortTask(int[] arr, int low, int high, int cutoff, MasterWorkerPool pool) {
            this.arr = arr;
            this.low = low;
            this.high = high;
            this.cutoff = cutoff;
            this.pool = pool;
        }

        @Override
        public void run() {
            int lo = low, hi = high;

            while (lo < hi) {
                if (hi - lo + 1 <= cutoff) {
                    QuickSortSequential.quickSort(arr, lo, hi);
                    return;
                }

                int p = QuickSortSequential.partition(arr, lo, hi);

                int leftLo = lo, leftHi = p;
                int rightLo = p + 1, rightHi = hi;
                int leftSize = leftHi - leftLo + 1;
                int rightSize = rightHi - rightLo + 1;

                if (leftSize >= rightSize) {
                    // Bigger half goes to the queue, keep the smaller one here.
                    submitOrSort(leftLo, leftHi, leftSize);
                    lo = rightLo;
                } else {
                    submitOrSort(rightLo, rightHi, rightSize);
                    hi = leftHi;
                }
            }
        }

        private void submitOrSort(int lo, int hi, int size) {
            if (size <= cutoff) {
                QuickSortSequential.quickSort(arr, lo, hi);
            } else {
                pool.submit(new QuickSortTask(arr, lo, hi, cutoff, pool));
            }
        }
    }
}
