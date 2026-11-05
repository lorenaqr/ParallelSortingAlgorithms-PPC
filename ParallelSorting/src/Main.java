import static algorithms.MergeSortSequential.mergeSort;
import static algorithms.QuickSortSequential.quickSort;
import algorithms.MergeSortForkJoin;
import algorithms.QuickSortForkJoin;
import benchmark.CSVWriter;
import utils.ArrayGenerator;

void main() {
    int numberOfThreads = Runtime.getRuntime().availableProcessors();

    //int size = 32768;
    int size = 33554432;
    long seed = 12345L;

    int cutoff = 1024;

    try(CSVWriter csv = new CSVWriter("testeResultados.csv")){
        int[] originalArray = ArrayGenerator.generateIntArray(size, ArrayGenerator.Distribution.UNIFORM, seed);
        int[] arr = originalArray.clone();

        ForkJoinPool pool = new ForkJoinPool(numberOfThreads);

        long start = System.nanoTime();

        pool.invoke(new MergeSortForkJoin(arr, cutoff));
        //System.out.println(Arrays.toString(sortedArr));
        pool.shutdown();

        //    mergeSort(arr1, 0, arr1.length - 1);
        //    quickSort(arr2, 0, arr2.length - 1);

        long end = System.nanoTime();
        long executionTime = end - start;

        csv.writeResult("MergeSort", "fork/join", "int",size,"Uniform",0,numberOfThreads,executionTime, seed);
    } catch(IOException e){
        e.printStackTrace();
    }
}
