package algorithm;

public class LCS1D {
    private final String rows, columns;
    private int[] previous, current;
    private int i = 1, j = 0;

    //use the shorter sequence for the columns
    public LCS1D(String first, String second){
        boolean swap = first.length() < second.length();
        rows = swap ? second : first;
        columns = swap ? first : second;
        previous = new int[columns.length() + 1];
        current = new int[columns.length() + 1];
    }
    //Time: O(min(m, n)) | Space: O(min(m, n))

    public void nextCell(){
        if (columns.isEmpty() || (i == rows.length() && j == columns.length())) return;
        if (j == columns.length()){
            int[] temp = previous;
            previous = current;
            current = temp;
            i++;
            j = 0;
        }

        j++;
        if (rows.charAt(i-1) == columns.charAt(j-1)){
            current[j] = previous[j-1] + 1; // diagonal
        }else{
            current[j] = Math.max(previous[j], current[j-1]); // up, left
        }
    }
    //Time: O(1) | Space: O(1)

    public static int calculateLength(String first, String second){
        if (first.isEmpty() || second.isEmpty()) return 0;
        LCS1D dp = new LCS1D(first, second);
        for (int row = 1; row <= dp.rows.length(); row++) {
            for (int col = 1; col <= dp.columns.length(); col++) {
                dp.nextCell();
            }
        }
        return dp.current[dp.columns.length()];
    }
    //Time: O(m * n) | Space: O(min(m, n))

    public int getPrevious(int column){ return previous[column]; }
    public int getCurrent(int column){ return current[column]; }
    public int getRow(){ return i; }
    public int getColumn(){ return j; }
    public String getRows(){ return rows; }
    public String getColumns(){ return columns; }
}
