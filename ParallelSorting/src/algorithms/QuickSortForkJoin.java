package algorithms;

import java.util.concurrent.RecursiveTask;

public class QuickSortForkJoin extends RecursiveTask<int[]> {

    private final int[] arr;
    private final int low;
    private final int high;
    private final int cutoff;

    public QuickSortForkJoin(int[] arr, int low, int high, int cutoff) {
        this.arr = arr;
        this.low = low;
        this.high = high;
        this.cutoff = cutoff;
    }

    @Override
    protected int[] compute() {
        // array de 1 elemento
        if (low >= high) {
            return arr;
        }

        // Granularity reached -> sequential sort of the sub-range.
        if (high - low + 1 <= cutoff) {
            QuickSortSequential.quickSort(arr, low, high);
            return arr;
        }

        // Hoare partition: [low..q] and [q+1..high]. --> escolhe o pivot
        int q = QuickSortSequential.partition(arr, low, high);

        // cria 2 novas tasks
        QuickSortForkJoin left = new QuickSortForkJoin(arr, low, q, cutoff);
        QuickSortForkJoin right = new QuickSortForkJoin(arr, q + 1, high, cutoff);

        // coloca a left(task) na fila de tarefas do ForkJoinPool, permitindo que seja executada por outro worker
        left.fork();
        // executa a right(task) diretamente nesta thread(atual, que esta a executar o método compute)
        right.compute();
        // espera que a left(task) termine
        left.join();

        return arr;
    }
}
