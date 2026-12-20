package test;

import algorithm.MergeSort;
import model.MatchResult;
import model.Suspect;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MergeSortTest {

    // Create sample data for testing
    private MatchResult createResult(String id, double similarity) {

        Suspect suspect = new Suspect(id, "ACGT");

        return new MatchResult(suspect, 0, "", similarity);
    }

    // TC01: Normal sorting
    @Test
    public void testNormalSorting() {

        MatchResult[] results = {
                createResult("S001", 70),
                createResult("S002", 95),
                createResult("S003", 60),
                createResult("S004", 85)
        };

        MergeSort.sort(results);

        assertEquals(95.0, results[0].getSimilarity());
        assertEquals(85.0, results[1].getSimilarity());
        assertEquals(70.0, results[2].getSimilarity());
        assertEquals(60.0, results[3].getSimilarity());
    }

    // TC02: Empty array
    @Test
    public void testEmptyArray() {

        MatchResult[] results = {};

        MergeSort.sort(results);

        assertEquals(0, results.length);
    }

    // TC03: Single element
    @Test
    public void testSingleElement() {

        MatchResult[] results = {
                createResult("S001", 80)
        };

        MergeSort.sort(results);

        assertEquals(80.0, results[0].getSimilarity());
    }

    // TC04: Already sorted
    @Test
    public void testAlreadySorted() {

        MatchResult[] results = {
                createResult("S001", 90),
                createResult("S002", 80),
                createResult("S003", 70)
        };

        MergeSort.sort(results);

        assertEquals(90.0, results[0].getSimilarity());
        assertEquals(80.0, results[1].getSimilarity());
        assertEquals(70.0, results[2].getSimilarity());
    }

    // TC05: Ascending order
    @Test
    public void testAscendingOrder() {

        MatchResult[] results = {
                createResult("S001", 20),
                createResult("S002", 50),
                createResult("S003", 90)
        };

        MergeSort.sort(results);

        assertEquals(90.0, results[0].getSimilarity());
        assertEquals(50.0, results[1].getSimilarity());
        assertEquals(20.0, results[2].getSimilarity());
    }

    // TC06: Equal scores must preserve original order
    @Test
    public void testStableSorting() {

        MatchResult[] results = {
                createResult("S001", 90),
                createResult("S002", 70),
                createResult("S003", 90),
                createResult("S004", 95)
        };

        MergeSort.sort(results);

        assertEquals("S004", results[0].getSuspect().getId());
        assertEquals("S001", results[1].getSuspect().getId());
        assertEquals("S003", results[2].getSuspect().getId());
        assertEquals("S002", results[3].getSuspect().getId());
    }

    // TC07: Odd number of elements
    @Test
    public void testOddSize() {

        MatchResult[] results = {
                createResult("S001", 50),
                createResult("S002", 90),
                createResult("S003", 30)
        };

        MergeSort.sort(results);

        assertEquals(90.0, results[0].getSimilarity());
        assertEquals(50.0, results[1].getSimilarity());
        assertEquals(30.0, results[2].getSimilarity());
    }

    // TC08: Decimal similarity values
    @Test
    public void testDecimalValues() {

        MatchResult[] results = {
                createResult("S001", 85.71),
                createResult("S002", 85.79),
                createResult("S003", 85.75)
        };

        MergeSort.sort(results);

        assertEquals(85.79, results[0].getSimilarity());
        assertEquals(85.75, results[1].getSimilarity());
        assertEquals(85.71, results[2].getSimilarity());
    }
}