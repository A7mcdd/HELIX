package algorithm;

import datastructures.SuspectList;
import model.MatchResult;
import model.Suspect;

public class DNAMatcher1D extends DNAMatcher {

    private long matchingTime,sortingTime,totalTime;

    private double calculateSimilarity(int length1, int length2,int lcsLength){
        if (length1 == 0 && length2 ==0){return 0; }

        return (2.0*lcsLength / ((double) length1+length2)) *100;
    }
    //Time: O(1) | Space: O(1)

    //compare crime DNA with one suspect
    private MatchResult matchOne(String crimeDNA, Suspect suspect){
        int length = LCS1D.calculateLength(crimeDNA, suspect.getDnaSequence());
        // null means the sequence has not been reconstructed yet.
        String sequence = length == 0 ? "" : null;

        double similarity = calculateSimilarity(crimeDNA.length(),suspect.getLength(),length);

        return new MatchResult(suspect,length,sequence,similarity);
    }
    //Time: O(m * n) | Space: O(min(m, n))

    //assign ranks and handel equals scores
    private void assignRanks(MatchResult[] results){
        if (results.length == 0){return;}

        results[0].setRank(1);

        for (int i = 1; i < results.length; i++) {

            //if we have same similarity -> same rank
            if(results[i].getSimilarity() == results[i-1].getSimilarity()){
                results[i].setRank(results[i-1].getRank());
            }else{
                results[i].setRank(i+1);
            }


        }

    }
    //Time: O(k) | Space: O(1)

    //we compare crime DNA with all suspects
    @Override
    public MatchResult[] matchAll(String crimeDNA, SuspectList suspects){
        long startTime = System.nanoTime();

        MatchResult[] results = new MatchResult[suspects.size()];

        //compare each suspect by lcs
        for (int i = 0; i < suspects.size(); i++) {
            Suspect cur = suspects.get(i);
            results[i] = matchOne(crimeDNA,cur);
        }

        long engMatching = System.nanoTime();

        //sort results (desc)
        MergeSort.sort(results);
        long endSorting = System.nanoTime();

        //assign ranks
        assignRanks(results);
        long endTime = System.nanoTime();

        //calculate times
        matchingTime = engMatching - startTime;
        sortingTime = endSorting - engMatching;
        totalTime = endTime - startTime;

        return results;
    }
    // Time: O(k * m * n + k log k) | Extra space: O(k + min(m, n)), excluding output
    // k = suspects, m = sample length, n = maximum suspect length

    @Override
    public long getMatchingTime() {
        return matchingTime;
    }

    @Override
    public long getSortingTime() {
        return sortingTime;
    }

    @Override
    public long getTotalTime() {
        return totalTime;
    }
}
