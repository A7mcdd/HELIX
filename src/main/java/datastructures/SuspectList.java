package datastructures;

import model.Suspect;

public class SuspectList {
    private Suspect[] suspects;
    private int size;

    public SuspectList(){
        suspects = new Suspect[10];
        size = 0;
    }

    public void add(Suspect suspect){
        //check if array is full
        if (size == suspects.length){
            resize();
        }

        suspects[size] = suspect;
        size++;
    }

    public void resize(){
        Suspect[] newArray = new Suspect[suspects.length*2];

        for (int i = 0; i < size; i++) {
            newArray[i] = suspects[i];
        }

        suspects = newArray;
    }

    public Suspect get(int index) {
        if (index<0 || index >= size){
            throw  new IndexOutOfBoundsException("Invalid Index: "+ index);
        }
        return  suspects[index];
    }

    public int size() {
        return size;
    }
    public boolean isEmpty(){
        return size == 0;
    }
}
