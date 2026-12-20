package test;

import datastructures.IdHashTable;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class IdHashTableTest {

    // TC01: Insert a new ID
    @Test
    public void testAddNewId() {

        IdHashTable table = new IdHashTable();

        assertTrue(table.add("S001"));
    }

    // TC02: Reject duplicate ID
    @Test
    public void testDuplicateId() {

        IdHashTable table = new IdHashTable();

        assertTrue(table.add("S001"));
        assertFalse(table.add("S001"));
    }

    // TC03: Insert different IDs
    @Test
    public void testMultipleIds() {

        IdHashTable table = new IdHashTable();

        assertTrue(table.add("S001"));
        assertTrue(table.add("S002"));
        assertTrue(table.add("S003"));

        assertFalse(table.add("S002"));
    }

    // TC04: Different IDs with the same hash index
    @Test
    public void testCollision() {

        IdHashTable table = new IdHashTable();

        // Both IDs hash to index 8
        assertTrue(table.add("S001"));
        assertTrue(table.add("S010"));

        assertFalse(table.add("S001"));
        assertFalse(table.add("S010"));
    }

    // TC05: Linear probing wraps around to index 0
    @Test
    public void testWrapAround() {

        IdHashTable table = new IdHashTable();

        assertTrue(table.add("S001")); // Index 8
        assertTrue(table.add("S002")); // Index 9
        assertTrue(table.add("S010")); // Index 0

        assertFalse(table.add("S010"));
    }

    // TC06: Exceed the maximum load factor
    @Test
    public void testResizeBoundary() {

        IdHashTable table = new IdHashTable();

        for (int i = 0; i < 7; i++) {
            assertTrue(table.add("S" + i));
        }

        // Eighth insertion triggers resize
        assertTrue(table.add("S7"));

        assertFalse(table.add("S7"));
    }

    // TC07: Preserve IDs after rehashing
    @Test
    public void testRehashing() {

        IdHashTable table = new IdHashTable();

        for (int i = 0; i < 100; i++) {
            assertTrue(table.add("S" + i));
        }

        // All previous IDs must still exist
        for (int i = 0; i < 100; i++) {
            assertFalse(table.add("S" + i));
        }
    }

    // TC08: Large number of IDs
    @Test
    public void testLargeInput() {

        IdHashTable table = new IdHashTable();

        for (int i = 0; i < 10000; i++) {
            assertTrue(table.add("S" + i));
        }

        assertFalse(table.add("S0"));
        assertFalse(table.add("S5000"));
        assertFalse(table.add("S9999"));
    }
}