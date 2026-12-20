package model;

public class Suspect {
    private String id;
    private String dnaSequence;

    public Suspect(String id, String dnaSequence) {
        this.id = id;
        this.dnaSequence = dnaSequence;
    }

    public String getId() {
        return id;
    }

    public String getDnaSequence() {
        return dnaSequence;
    }

    public int getLength() {
        return dnaSequence.length();
    }

}
