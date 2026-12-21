package algorithm;

public class LCS {
    private String firstSequence;
    private String secondSequence;
    private int[][] dp;

    public LCS(String firstSequence, String secondSequence) {
        this.firstSequence = firstSequence;
        this.secondSequence = secondSequence;

        //The initial DP with Extra row and column
        dp = new int [firstSequence.length()+1][secondSequence.length()+1];
    }
    // Time: O((m+1) * (n+1)) | Space: O((m+1) * (n+1))

    //check if two char matches
    public boolean isMatch(int i,int j){
        return  firstSequence.charAt(i-1) == secondSequence.charAt(j-1);
    }
    //Time: O(1) | Space: O(1)

    //calculate and store one DP Cell
    public int calculateCell(int i,int j){
        if(isMatch(i,j)){
            dp[i][j] = dp[i-1][j-1] +1; //Match: ↖ + 1
        }else {
            dp[i][j] = Math.max(dp[i-1][j],dp[i][j-1]); //Mismatch: max(up ↑, left ←)
        }

        return dp[i][j];
    }
    //Time: O(1) | Space: O(1)
    //note: i separated it from the original function so i could use it in the visualization;

    //fill DP table
    public void buildTable(){
        for (int i = 1; i <= firstSequence.length(); i++) {
            for (int j = 1; j <= secondSequence.length(); j++) {
                calculateCell(i,j);
            }

        }
    }
    // Time: O(m * n) | Extra space: O(1) after table allocation

    //LCS length
    public int getLength(){
        return dp[firstSequence.length()][secondSequence.length()];
    }
    // Time: O(1) | Space: O(1)

    //to read any cell in visualization
    public int getValue(int i,int j) {
        return dp[i][j];
    }
    // Time: O(1) | Space: O(1)

    //reconstruct the LCS using back tracking
    public String reconstructLCS(){
        StringBuilder result = new StringBuilder();

        int i = firstSequence.length();
        int j = secondSequence.length();

        while (i>0 && j>0){
            if (isMatch(i,j)){ //save char and move ↖
                result.append(firstSequence.charAt(i-1));
                i--;
                j--;
            } else if (dp[i-1][j] >= dp[i][j-1]) {
                i--; //move up ↑
            }else{
                j--; //move left ←
            }
        }
        return result.reverse().toString();
    }
    //Time: O(m + n) | Space: O(L), L = LCS length

    //reset all DP cells for visualization
    public void resetTable(){
        for (int i = 0; i < dp.length; i++) {
            for (int j = 0; j < dp[i].length; j++) {
                dp[i][j] = 0;
            }
        }
    }
    //Time: O((m+1) * (n+1)) | Space: O(1)


}
