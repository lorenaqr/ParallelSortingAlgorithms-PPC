package utils;

import java.util.Arrays;
import java.util.Random;

public class ArrayGenerator {
    public enum Distribution {
        UNIFORM,
        GAUSSIAN,
        ZERO,
        BUCKET,
        SORTED,
        REVERSE_SORTED
    }

    private static final int INT_MIN = -1_000_000;
    private static final int INT_MAX = 1_000_000;

    private static final int NUM_BUCKETS = 16;

    public static int[] generateIntArray(int size, Distribution distribution, long seed){
        Random random = new Random();
        int[] array = new int[size];

        switch(distribution){
            case UNIFORM:
                for (int i = 0; i < size; i++) {
                    array[i] = random.nextInt(INT_MAX - INT_MIN + 1) + INT_MIN;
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
            case SORTED:
            case REVERSE_SORTED:
                for (int i = 0; i < size; i++){
                    array[i] = random.nextInt(INT_MAX - INT_MIN + 1) + INT_MIN;
                }

                Arrays.sort(array);
                if(distribution == Distribution.REVERSE_SORTED){
                    reverse(array);
                }
                break;
        }
        return array;
    }

    private static void reverse(int[] array){
        int left = 0;
        int right = array.length - 1;

        while(left < right){
            int temp = array[left];
            array[left] = array[right];
            array[right] = temp;

            left++;
            right++;
        }
    }
}


