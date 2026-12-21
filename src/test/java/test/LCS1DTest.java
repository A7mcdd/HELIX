package test;

import algorithm.DNAMatcher;
import algorithm.DNAMatcher1D;
import algorithm.LCS;
import algorithm.LCS1D;
import datastructures.SuspectList;
import model.MatchResult;
import model.Suspect;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class LCS1DTest {

    @Test
    public void compareLengths(){
        String[] samples = {"", "A", "C", "AAAA", "ACGT", "AGT", "GATTACA", "TACGTA"};
        for (String first : samples){
            for (String second : samples){
                LCS table = new LCS(first, second);
                table.buildTable();
                assertEquals(table.getLength(), LCS1D.calculateLength(first, second));
            }
        }
    }

    @Test
    public void compareEachStep(){
        LCS1D rows = new LCS1D("AGT", "ACGT");
        LCS table = new LCS("ACGT", "AGT");
        table.buildTable();
        for (int i = 1; i <= 4; i++){
            for (int j = 1; j <= 3; j++){
                rows.nextCell();
                assertEquals(i, rows.getRow());
                assertEquals(j, rows.getColumn());
                assertEquals(table.getValue(i-1, j), rows.getPrevious(j));
                assertEquals(table.getValue(i, j), rows.getCurrent(j));
            }
        }
    }

    @Test
    public void compareRankings(){
        SuspectList list = new SuspectList();
        String[] samples = {"AAAA", "AGT", "ACGT", "AC", "GT"};
        for (int i = 0; i < samples.length; i++){
            list.add(new Suspect("S" + i, samples[i]));
        }
        DNAMatcher1D matcher = new DNAMatcher1D();
        MatchResult[] expected = new DNAMatcher().matchAll("ACGT", list);
        MatchResult[] actual = matcher.matchAll("ACGT", list);
        assertEquals(4, matcher.getTopCount(actual));
        for (int i = 0; i < expected.length; i++){
            assertSame(expected[i].getSuspect(), actual[i].getSuspect());
            assertEquals(expected[i].getLcsLength(), actual[i].getLcsLength());
            assertEquals(expected[i].getSimilarity(), actual[i].getSimilarity(), 0.000001);
            assertEquals(expected[i].getRank(), actual[i].getRank());
            assertNull(actual[i].getLcsSequence());
        }
    }

    @Test
    public void testManyTies(){
        SuspectList list = new SuspectList();
        for (int i = 0; i < 10000; i++){
            list.add(new Suspect("S" + i, "ACGT".repeat(16)));
        }
        DNAMatcher1D matcher = new DNAMatcher1D();
        MatchResult[] rows = matcher.matchAll("ACGT".repeat(4), list);
        assertEquals(10000, matcher.getTopCount(rows));
        for (MatchResult row : rows){
            assertEquals(1, row.getRank());
            assertEquals(40.0, row.getSimilarity(), 0.000001);
            assertNull(row.getLcsSequence());
        }
    }
}
