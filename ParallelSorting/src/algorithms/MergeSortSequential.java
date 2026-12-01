package algorithms;

public class MergeSortSequential {
    static void merge(int[] array, int left, int middle, int right){
        int n1 = middle - left + 1;
        int n2 = right - middle;

        int[] Left = new int[n1];
        int[] Right = new int[n2];

        for(int i = 0; i < n1; i++){
            Left[i] = array[left + i];
        }
        for(int j = 0; j < n2; j++){
            Right[j] = array[middle + 1 + j];
        }

        int i = 0, j = 0;
        int k = left;

        while(i < n1 && j < n2){
            if(Left[i] <= Right[j]){
                array[k++] = Left[i++];
            } else{
                array[k++] = Right[j++];
            }
        }

        while(i < n1){
            array[k++] = Left[i++];
        }

        while(j < n2){
            array[k++] = Right[j++];
        }
    }

    public static void mergeSort(int[] array, int left, int right){
        if(left < right){
            int middle = left + (right - left) / 2;
            mergeSort(array, left, middle);
            mergeSort(array, middle +1, right);

            merge(array, left, middle, right);
        }
    }
}
