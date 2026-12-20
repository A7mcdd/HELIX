package model;

public class MatchResult {
    private Suspect suspect;
    private int lcsLength;
    private String lcsSequence;
    private double similarity;
    private int rank;

    public MatchResult(Suspect suspect, int lcsLength,String lcsSequence, double similarity) {
        this.suspect = suspect;
        this.lcsLength = lcsLength;
        this.lcsSequence = lcsSequence;
        this.similarity = similarity;
    }

    public Suspect getSuspect() {
        return suspect;
    }

    public int getLcsLength() {
        return lcsLength;
    }

    public String getLcsSequence() {
        return lcsSequence;
    }

    public double getSimilarity() {
        return similarity;
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }



}
