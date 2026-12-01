package utils;

import java.util.Arrays;
import java.util.Random;

public class ArrayGenerator {
    public enum Distribution {
        UNIFORM("Uniform"),
        GAUSSIAN("Gaussian"),
        ZERO("Zero"),
        BUCKET("Bucket"),
        SORTED("Sorted"),
        REVERSE_SORTED("Reverse_sorted");

        private final String label;

        Distribution(String label){
            this.label = label;
        }

        public String getLabel(){
            return label;
        }
    }

    private static final int INT_MIN = -1_000_000;
    private static final int INT_MAX = 1_000_000;
    private static final double DOUBLE_MIN = 1.0;
    private static final double DOUBLE_MAX = 2.0;

    private static final int NUM_BUCKETS = 16;

    public static int[] generateIntArray(int size, Distribution distribution, long seed){
        Random random = new Random(seed);
        int[] array = new int[size];

        switch(distribution){
            case UNIFORM:
            case SORTED:
            case REVERSE_SORTED:
                for (int i = 0; i < size; i++) {
                    array[i] = random.nextInt(INT_MAX - INT_MIN + 1) + INT_MIN;
                }

                if(distribution != Distribution.UNIFORM){
                    Arrays.sort(array);

                    if(distribution == Distribution.REVERSE_SORTED){
                        reverse(array);
                    }
                }
                break;
            case GAUSSIAN:
                for (int i = 0; i < size; i++) {
                    array[i] = (int) Math.round(random.nextGaussian() * 100_000);
                }
                break;
            case ZERO:
                break;
            case BUCKET:
                for(int i = 0; i < size; i++){
                    array[i] = random.nextInt(NUM_BUCKETS);
                }
                break;
        }
        return array;
    }

    private static double[] generateDoubleArray(int size, Distribution distribution, long seed){
        Random random = new Random(seed);
        double[] array = new double[size];

        switch(distribution){
            case UNIFORM:
            case SORTED:
            case REVERSE_SORTED:
                for(int i = 0; i < size; i++){
                    array[i] = random.nextDouble() * DOUBLE_MAX - DOUBLE_MIN;
                }

                if(distribution != Distribution.UNIFORM){
                    Arrays.sort(array);

                    if(distribution == Distribution.REVERSE_SORTED){
                        reverse(array);
                    }
                }
                break;

            case GAUSSIAN:
                for(int i = 0; i < size; i++){
                    array[i] = random.nextGaussian();
                }
                break;

            case ZERO:
                break;

            case BUCKET:
                for(int i = 0; i < size; i++){
                    array[i] = random.nextDouble(NUM_BUCKETS);
                }
                break;
        }
        return array;
    }

    // Auxiliary methods -> Reverse sorted
    private static void reverse(int[] array){
        int left = 0;
        int right = array.length - 1;

        while(left < right){
            int temp = array[left];
            array[left] = array[right];
            array[right] = temp;

            left++;
            right--;
        }
    }

    private static void reverse(double[] array){
        int left = 0;
        int right = array.length - 1;

        while(left < right){
            double temp = array[left];
            array[left] = array[right];
            array[right] = temp;

            left++;
            right--;
        }
    }
}


