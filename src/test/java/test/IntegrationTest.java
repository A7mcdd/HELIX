package test;

import algorithm.DNAMatcher;
import datastructures.SuspectList;
import file.FileLoader;
import model.MatchResult;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class IntegrationTest {

    @TempDir
    Path tempDir;

    @Test
    public void testCompleteSystem() throws IOException {

        // Prepare input files
        Path crimeFile = tempDir.resolve("crime.txt");
        Path suspectsFile = tempDir.resolve("suspects.csv");

        Files.writeString(crimeFile, "ACGT");

        Files.writeString(suspectsFile,
                "ID,DNA\n" +
                        "S001,AAAA\n" +
                        "S002,ACGT\n" +
                        "S003,AGT\n" +
                        "S004,AC\n" +
                        "S005,GT\n" +
                        "S006,XXXX\n" +
                        "S001,TTTT");

        // Load files
        FileLoader loader = new FileLoader();

        String crimeDNA =
                loader.loadCrimeScene(crimeFile.toFile());

        SuspectList suspects =
                loader.loadSuspects(suspectsFile.toFile());

        // Compare and rank
        DNAMatcher matcher = new DNAMatcher();

        MatchResult[] results =
                matcher.matchAll(crimeDNA, suspects);

        // Verify results
        assertEquals(5, suspects.size());

        assertEquals("S002",
                results[0].getSuspect().getId());

        assertEquals(100.0,
                results[0].getSimilarity(), 0.001);

        assertEquals("ACGT",
                results[0].getLcsSequence());

        assertEquals(3, results[2].getRank());
        assertEquals(3, results[3].getRank());

        assertEquals(4, matcher.getTopCount(results));

        assertTrue(loader.getLoadSummary()
                .contains("Invalid Records: 1"));

        assertTrue(loader.getLoadSummary()
                .contains("Duplicate IDs: 1"));
    }
}