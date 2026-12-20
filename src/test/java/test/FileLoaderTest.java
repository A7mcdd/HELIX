package test;

import datastructures.SuspectList;
import file.FileLoader;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class FileLoaderTest {

    @TempDir
    Path tempDir;

    // Create a temporary test file
    private File createFile(String name, String content)
            throws IOException {

        Path path = tempDir.resolve(name);

        Files.writeString(path, content);

        return path.toFile();
    }

    // TC01: Valid crime scene
    @Test
    public void testLoadCrimeScene() throws IOException {

        FileLoader loader = new FileLoader();

        File file = createFile("crime.txt", "acgt");

        assertEquals("ACGT", loader.loadCrimeScene(file));
    }

    // TC02: Multiple DNA lines
    @Test
    public void testMultipleLines() throws IOException {

        FileLoader loader = new FileLoader();

        File file = createFile("crime.txt", "ACGT\nTTAA");

        assertEquals("ACGTTTAA",
                loader.loadCrimeScene(file));
    }

    // TC03: Invalid DNA
    @Test
    public void testInvalidCrimeScene() throws IOException {

        FileLoader loader = new FileLoader();

        File file = createFile("crime.txt", "ACXT");

        assertThrows(IllegalArgumentException.class,
                () -> loader.loadCrimeScene(file));
    }

    // TC04: Empty crime scene
    @Test
    public void testEmptyCrimeScene() throws IOException {

        FileLoader loader = new FileLoader();

        File file = createFile("crime.txt", "");

        assertThrows(IllegalArgumentException.class,
                () -> loader.loadCrimeScene(file));
    }

    // TC05: Load CSV with header
    @Test
    public void testLoadCSV() throws IOException {

        FileLoader loader = new FileLoader();

        File file = createFile("suspects.csv",
                "ID,DNA\nS001,ACGT\nS002,TTAA");

        SuspectList list = loader.loadSuspects(file);

        assertEquals(2, list.size());
        assertEquals("S001", list.get(0).getId());
        assertEquals("TTAA", list.get(1).getDnaSequence());
    }

    // TC06: Load TXT without header
    @Test
    public void testLoadTXT() throws IOException {

        FileLoader loader = new FileLoader();

        File file = createFile("suspects.txt",
                "S001 ACGT\nS002 TTAA");

        SuspectList list = loader.loadSuspects(file);

        assertEquals(2, list.size());
        assertEquals("S002", list.get(1).getId());
    }

    // TC07: Duplicate IDs
    @Test
    public void testDuplicateIds() throws IOException {

        FileLoader loader = new FileLoader();

        File file = createFile("suspects.csv",
                "S001,ACGT\nS001,AAAA\nS002,TTAA");

        SuspectList list = loader.loadSuspects(file);

        assertEquals(2, list.size());
        assertEquals("ACGT", list.get(0).getDnaSequence());

        assertTrue(loader.getLoadSummary()
                .contains("Duplicate IDs: 1"));
    }

    // TC08: Invalid records
    @Test
    public void testInvalidRecords() throws IOException {

        FileLoader loader = new FileLoader();

        File file = createFile("suspects.csv",
                "S001,ACGT\nS002,ACXT\nS003,\n,AAAA");

        SuspectList list = loader.loadSuspects(file);

        assertEquals(1, list.size());

        assertTrue(loader.getLoadSummary()
                .contains("Invalid Records: 3"));

        assertTrue(loader.getErrorDetails()
                .contains("Line 2"));
    }

    // TC09: No valid records
    @Test
    public void testNoValidRecords() throws IOException {

        FileLoader loader = new FileLoader();

        File file = createFile("suspects.csv",
                "S001,XXXX\nS002,1234");

        assertThrows(IllegalArgumentException.class,() -> loader.loadSuspects(file));
    }

    // TC10: Reset statistics between loads
    @Test
    public void testReloadDatabase() throws IOException {

        FileLoader loader = new FileLoader();

        File first = createFile("first.csv",
                "S001,ACGT\nS001,AAAA");

        File second = createFile("second.csv",
                "S001,TTAA");

        loader.loadSuspects(first);

        SuspectList list = loader.loadSuspects(second);

        assertEquals(1, list.size());
        assertEquals("TTAA", list.get(0).getDnaSequence());

        assertTrue(loader.getLoadSummary()
                .contains("Duplicate IDs: 0"));

        assertEquals("", loader.getErrorDetails());
    }

    // TC11: Invalid record followed by a valid ID
    @Test
    public void testInvalidThenValidId() throws IOException {

        FileLoader loader = new FileLoader();

        File file = createFile("suspects.csv",
                "S001,ACXT\nS001,ACGT");

        SuspectList list = loader.loadSuspects(file);

        assertEquals(1, list.size());
        assertEquals("ACGT", list.get(0).getDnaSequence());
    }
}