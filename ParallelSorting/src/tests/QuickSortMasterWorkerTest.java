package tests;

import algorithms.MasterWorkerPool;
import algorithms.QuickSortMasterWorker;
import algorithms.QuickSortSequential;
import utils.ArrayGenerator;

import java.util.Arrays;
import java.util.Random;

public class QuickSortMasterWorkerTest {

    private static final int[] SIZES = {
            0, 1, 2, 3, 4, 5, 7, 10, 17, 100, 1_000,
            1_023, 1_024, 1_025, 5_000, 32_768, 99_999, 100_000
    };
    private static final int[] CUTOFFS = {1, 2, 3, 16, 100, 1_000, 100_000, 1_000_000};
    private static final int[] THREADS = {1, 2, 4, 8};

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Teste QuickSort Master/Worker ===");

        // 0) QuickSort SEQUENCIAL isolado: se falhar aqui, o problema está no teu
        //    QuickSortSequential, não no master/worker.
        int seqFailures = 0;
        Random r0 = new Random(7);
        for (int t = 0; t < 2_000; t++) {
            int size = r0.nextInt(200);
            int[] a = new int[size];
            for (int i = 0; i < size; i++) a[i] = r0.nextInt(100) - 50;
            int[] exp = a.clone();
            Arrays.sort(exp);
            try {
                if (size > 0) QuickSortSequential.quickSort(a, 0, a.length - 1);
                if (!Arrays.equals(exp, a)) seqFailures++;
            } catch (Throwable e) {
                seqFailures++;
            }
        }
        System.out.println("[0] QuickSort sequencial isolado: "
                + (seqFailures == 0 ? "OK" : "FALHOU em " + seqFailures + "/2000 casos -> corrige o QuickSortSequential primeiro"));
        System.out.println();

        // 1) Distribuições do ArrayGenerator
        for (int threads : THREADS) {
            try (MasterWorkerPool pool = new MasterWorkerPool(threads)) {
                for (int size : SIZES) {
                    for (ArrayGenerator.Distribution d : ArrayGenerator.Distribution.values()) {
                        int[] original = ArrayGenerator.generateIntArray(size, d, 42L);
                        for (int cutoff : CUTOFFS) {
                            check(original, cutoff, pool,
                                    "dist=" + d.getLabel() + " size=" + size
                                            + " cutoff=" + cutoff + " threads=" + threads);
                        }
                    }
                }
            }
        }

        // 2) Arrays aleatórios com tamanhos arbitrários e muitos duplicados
        Random rnd = new Random(123);
        try (MasterWorkerPool pool = new MasterWorkerPool(4)) {
            for (int t = 0; t < 300; t++) {
                int size = rnd.nextInt(5_000);
                int cutoff = 1 + rnd.nextInt(600);
                int[] original = new int[size];
                for (int i = 0; i < size; i++) {
                    original[i] = rnd.nextInt(2_001) - 1_000;
                }
                check(original, cutoff, pool,
                        "random#" + t + " size=" + size + " cutoff=" + cutoff + " threads=4");
            }
        }

        // 3) Valores extremos (int mínimo/máximo)
        try (MasterWorkerPool pool = new MasterWorkerPool(4)) {
            int[] extremes = {Integer.MAX_VALUE, Integer.MIN_VALUE, 0, -1, 1,
                    Integer.MAX_VALUE, Integer.MIN_VALUE, 0, 5};
            for (int cutoff : new int[]{1, 2, 4, 100}) {
                check(extremes, cutoff, pool, "extremos cutoff=" + cutoff);
            }
        }

        // 4) Tamanhos grandes do benchmark, todas as distribuições
        for (int threads : new int[]{2, 8}) {
            try (MasterWorkerPool pool = new MasterWorkerPool(threads)) {
                for (int size : new int[]{1 << 20, 1 << 22}) {
                    for (ArrayGenerator.Distribution d : ArrayGenerator.Distribution.values()) {
                        int[] original = ArrayGenerator.generateIntArray(size, d, 42L);
                        for (int cutoff : new int[]{256, 16_384}) {
                            check(original, cutoff, pool,
                                    "GRANDE dist=" + d.getLabel() + " size=" + size
                                            + " cutoff=" + cutoff + " threads=" + threads);
                        }
                    }
                }
            }
        }

        System.out.println();
        System.out.println("Passaram: " + passed + " | Falharam: " + failed);
        System.out.println(failed == 0 ? "TUDO OK ✔" : "HÁ FALHAS ✘");
    }

    private static void check(int[] original, int cutoff, MasterWorkerPool pool, String description) {
        int[] actual = original.clone();
        int[] expected = original.clone();
        Arrays.sort(expected);

        try {
            QuickSortMasterWorker.sort(actual, cutoff, pool);
        } catch (Throwable e) {
            failed++;
            System.out.println("FALHOU (exceção) -> " + description + ": " + e
                    + (e.getCause() != null ? " | causa: " + e.getCause() : ""));
            return;
        }

        if (Arrays.equals(expected, actual)) {
            passed++;
        } else {
            failed++;
            int idx = firstDifference(expected, actual);
            if (idx < 0) {
                System.out.println("FALHOU (race) -> " + description
                        + " | o array ainda estava a ser alterado por workers depois de sort() retornar"
                        + " (verifica o submit/awaitIdle da MasterWorkerPool)");
            } else {
                System.out.println("FALHOU (resultado errado) -> " + description
                        + " | 1ª diferença no índice " + idx
                        + ": esperado=" + expected[idx] + " obtido=" + actual[idx]);
            }
        }
    }

    private static int firstDifference(int[] a, int[] b) {
        for (int i = 0; i < a.length; i++) {
            if (a[i] != b[i]) return i;
        }
        return -1;
    }
}
