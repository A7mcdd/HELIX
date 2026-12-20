package datastructures;

public class IdHashTable {
    private String[] table;
    private int size;

    private static final double MAX_LOAD_FACTOR = 0.7;

    public IdHashTable(){
        table = new String[10];
        size=0;
    }

    //convert ID -> table index
    private int hash(String id){
      long value=0;

        for (int i = 0; i < id.length(); i++) {
            value = (value*31 + id.charAt(i))% table.length;
        }
        return (int) value;
    }

    //insert using linear probing
    private boolean insertWithoutResize(String id){
        int index = hash(id);

        while (table[index] != null) {

            //duplicate ID
            if (table[index].equals(id)) {
                return false;
            }
            index = (index + 1) % table.length; //move to next index
        }

        //we insert the new id
        table[index] = id;
        size++;

        return true;
    }

    //add new id & check the load factor
    public boolean add(String id){
        if ((double)(size+1)/ table.length>MAX_LOAD_FACTOR){
            resize();
        }

        return insertWithoutResize(id);
    }

    public void resize(){
        String[] oldTable = table;
        table = new String[oldTable.length*2];
        size=0;

        //reinsert ids
        for (int i = 0; i < oldTable.length; i++) {
            if (oldTable[i] != null){
                insertWithoutResize(oldTable[i]);
            }
        }
    }




}
