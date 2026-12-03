package algorithms;

import java.util.ArrayDeque;
import java.util.Queue;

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
        if (arr.length < 2) {
            return;
        }

        Queue<int[]> partitions = new ArrayDeque<>();

        // partition inicial
        partitions.add(new int[]{0, arr.length - 1});

        while(!partitions.isEmpty()){
            int[] current = partitions.poll();

            int low = current[0];
            int high = current[1];
            int size = high - low + 1;

            if(size <= cutoff){
                pool.submit(() -> QuickSortSequential.quickSort(arr, low, high));
                continue;
            }

            // Master divide a partition
            int p = QuickSortSequential.partition(arr, low, high);

            int leftLow = low;
            int leftHigh = p;

            int rightLow = p + 1;
            int rightHigh = high;

            if (leftLow < leftHigh) {
                partitions.add(new int[]{leftLow, leftHigh});
            }

            if (rightLow < rightHigh) {
                partitions.add(new int[]{rightLow, rightHigh});
            }
        }
        pool.awaitIdle();
    }
}
