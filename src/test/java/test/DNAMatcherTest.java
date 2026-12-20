package test;

import algorithm.DNAMatcher;
import datastructures.SuspectList;
import model.MatchResult;
import model.Suspect;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class DNAMatcherTest {

    // TC01: Identical DNA sequences
    @Test
    public void testIdenticalDNA() {

        DNAMatcher matcher = new DNAMatcher();
        SuspectList list = new SuspectList();

        list.add(new Suspect("S001", "ACGT"));

        MatchResult[] results = matcher.matchAll("ACGT", list);

        assertEquals(100.0, results[0].getSimilarity(), 0.001);
        assertEquals(4, results[0].getLcsLength());
        assertEquals("ACGT", results[0].getLcsSequence());
        assertEquals(1, results[0].getRank());
    }

    // TC02: No common characters
    @Test
    public void testNoMatch() {

        DNAMatcher matcher = new DNAMatcher();
        SuspectList list = new SuspectList();

        list.add(new Suspect("S001", "CCCC"));

        MatchResult[] results = matcher.matchAll("AAAA", list);

        assertEquals(0.0, results[0].getSimilarity(), 0.001);
        assertEquals(0, results[0].getLcsLength());
        assertEquals("", results[0].getLcsSequence());
    }

    // TC03: Similarity formula
    @Test
    public void testSimilarityCalculation() {

        DNAMatcher matcher = new DNAMatcher();
        SuspectList list = new SuspectList();

        list.add(new Suspect("S001", "AGT"));

        MatchResult[] results = matcher.matchAll("ACGT", list);

        assertEquals(85.7142857,
                results[0].getSimilarity(), 0.001);
    }

    // TC04: Descending ranking
    @Test
    public void testRanking() {

        DNAMatcher matcher = new DNAMatcher();
        SuspectList list = new SuspectList();

        list.add(new Suspect("S001", "AAAA"));
        list.add(new Suspect("S002", "ACGT"));
        list.add(new Suspect("S003", "AGT"));

        MatchResult[] results = matcher.matchAll("ACGT", list);

        assertEquals("S002", results[0].getSuspect().getId());
        assertEquals("S003", results[1].getSuspect().getId());
        assertEquals("S001", results[2].getSuspect().getId());

        assertEquals(1, results[0].getRank());
        assertEquals(2, results[1].getRank());
        assertEquals(3, results[2].getRank());
    }

    // TC05: Tie at third position
    @Test
    public void testThirdPlaceTie() {

        DNAMatcher matcher = new DNAMatcher();
        SuspectList list = new SuspectList();

        list.add(new Suspect("S001", "ACGT"));
        list.add(new Suspect("S002", "AGT"));
        list.add(new Suspect("S003", "AC"));
        list.add(new Suspect("S004", "GT"));
        list.add(new Suspect("S005", "AAAA"));

        MatchResult[] results = matcher.matchAll("ACGT", list);

        assertEquals(3, results[2].getRank());
        assertEquals(3, results[3].getRank());
        assertEquals(5, results[4].getRank());

        assertEquals(4, matcher.getTopCount(results));
    }

    // TC06: Less than three suspects
    @Test
    public void testLessThanThree() {

        DNAMatcher matcher = new DNAMatcher();
        SuspectList list = new SuspectList();

        list.add(new Suspect("S001", "ACGT"));
        list.add(new Suspect("S002", "AGT"));

        MatchResult[] results = matcher.matchAll("ACGT", list);

        assertEquals(2, matcher.getTopCount(results));
    }

    // TC07: Empty suspect list
    @Test
    public void testEmptyList() {

        DNAMatcher matcher = new DNAMatcher();
        SuspectList list = new SuspectList();

        MatchResult[] results = matcher.matchAll("ACGT", list);

        assertEquals(0, results.length);
        assertEquals(0, matcher.getTopCount(results));
    }

    // TC08: All suspects have equal scores
    @Test
    public void testAllEqualScores() {

        DNAMatcher matcher = new DNAMatcher();
        SuspectList list = new SuspectList();

        list.add(new Suspect("S001", "ACGT"));
        list.add(new Suspect("S002", "ACGT"));
        list.add(new Suspect("S003", "ACGT"));
        list.add(new Suspect("S004", "ACGT"));

        MatchResult[] results = matcher.matchAll("ACGT", list);

        for (int i = 0; i < results.length; i++) {
            assertEquals(1, results[i].getRank());
        }

        assertEquals(4, matcher.getTopCount(results));
    }
}