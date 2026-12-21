package algorithm;

import model.MatchResult;

public class MergeSort {
    public static void sort(MatchResult[] results){
        if (results.length <=1){
            return;
        }

        MatchResult[] temp = new MatchResult[results.length];

        mergeSort(results,temp,0,results.length-1);
    }
    //Time: O(n log n) | Space: O(n) including temp
    public static void mergeSort(MatchResult[] results,MatchResult[] temp,int left,int right){
        //base case
        if (left>=right){
            return;
        }

        int mid = left + (right-left)/2;

        mergeSort(results,temp,left,mid);//left half
        mergeSort(results, temp, mid+1, right);//right half

        //merge both sorted halves
        merge(results, temp, left, mid, right);
    }
    //Time: O(n log n) | Stack: O(log n), temp already allocated
    public static void merge(MatchResult[] results,MatchResult[] temp,int left, int mid,int right){
        //pointers
        int i = left;
        int j = mid+1;
        int k = left;

        //compare halves
        while (i<= mid && j<= right){
            if(results[i].getSimilarity() >= results[j].getSimilarity()){
                temp[k] = results[i];
                i++;
            }else {
                temp[k] = results[j];
                j++;
            }
            k++;
        }

        //insert remaining elements
        while (i <= mid){
            temp[k] = results[i];
            i++;k++;
        }
        while (j <= right){
            temp[k] = results[j];
            j++;k++;
        }

        //copy back to original array
        for (int index = left; index <= right ; index++) {
            results[index] = temp[index];
        }

    }
    //Time: O(n) | Extra space: O(1) using the shared temp array
}
