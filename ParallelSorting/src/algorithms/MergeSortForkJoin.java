package algorithms;

import java.util.concurrent.RecursiveTask;

public class MergeSortForkJoin extends RecursiveTask<int[]> {

    private final int[] arr;
    private final int lo;
    private final int hi;
    private final int[] aux;
    private final int cutoff;

    /**
     * Public entry point kept compatible with the benchmark/tests: sorts the
     * whole array. One auxiliary buffer is allocated for the whole sort and
     * shared by every task (no more Arrays.copyOfRange at every node).
     */
    public MergeSortForkJoin(int[] arr, int cutoff) {
        this(arr, 0, arr.length - 1, new int[arr.length], cutoff);
    }

    private MergeSortForkJoin(int[] arr, int lo, int hi, int[] aux, int cutoff) {
        this.arr = arr;
        this.lo = lo;
        this.hi = hi;
        this.aux = aux;
        this.cutoff = cutoff;
    }

    @Override
    protected int[] compute() {
        // se apenas tiver 1 elemento
        if (lo >= hi) {
            return arr;
        }

        // se o tamanho do array for menor/igual que o cutoff --> sequential
        if (hi - lo + 1 <= cutoff) {
            MergeSortSequential.mergeSortShared(arr, lo, hi, aux);
            return arr;
        }

        // encontra o meio
        int mid = lo + (hi - lo) / 2;

        // cria 2 novas tasks
        MergeSortForkJoin left = new MergeSortForkJoin(arr, lo, mid, aux, cutoff);
        MergeSortForkJoin right = new MergeSortForkJoin(arr, mid + 1, hi, aux, cutoff);

        // coloca a left(task) na fila de tarefas do ForkJoinPool, permitindo que seja executada por outro worker
        left.fork();
        // executa a right(task) diretamente nesta thread(atual, que esta a executar o método compute)
        right.compute();
        // espera que a left(task) termine
        left.join();

        // as 2 metades que precisam de ser combinadas(ordenadas)
        MergeSortSequential.mergeShared(arr, lo, mid, hi, aux);
        return arr;
    }
}
