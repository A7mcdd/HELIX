package test;

import algorithm.LCS;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class LCSTest {

    @Test
    public void testNormalSequences() {

        // Arrange
        LCS lcs = new LCS("ACGT", "AGT");

        // Act
        lcs.buildTable();

        // Assert
        assertEquals(3, lcs.getLength());
    }

    @Test
    public void testIdenticalSequences() {
        LCS lcs = new LCS("ACGT", "ACGT");

        lcs.buildTable();

        assertEquals(4, lcs.getLength());
    }

    @Test
    public void testNoCommonCharacters() {
        LCS lcs = new LCS("AAAA", "CCCC");

        lcs.buildTable();

        assertEquals(0, lcs.getLength());
    }

    @Test
    public void testEmptySequence() {
        LCS lcs = new LCS("", "ACGT");

        lcs.buildTable();

        assertEquals(0, lcs.getLength());
    }

    @Test
    public void testReconstructLCS() {

        LCS lcs = new LCS("ACGT", "AGT");

        lcs.buildTable();

        assertEquals("AGT", lcs.reconstructLCS());
    }

    @Test
    public void testEmptyLCS() {

        LCS lcs = new LCS("AAAA", "CCCC");

        lcs.buildTable();

        assertEquals("", lcs.reconstructLCS());
    }

    @Test
    public void testResetTable() {

        LCS lcs = new LCS("ACGT", "AGT");

        lcs.buildTable();

        assertEquals(3, lcs.getLength());

        lcs.resetTable();

        assertEquals(0, lcs.getLength());
        assertEquals(0, lcs.getValue(1, 1));
    }
}