package test;

import datastructures.SuspectList;
import model.Suspect;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class SuspectListTest {

    // TC01: Initial state
    @Test
    public void testEmptyList() {

        SuspectList list = new SuspectList();

        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    // TC02: Add one suspect
    @Test
    public void testAddSuspect() {

        SuspectList list = new SuspectList();

        Suspect suspect = new Suspect("S001", "ACGT");

        list.add(suspect);

        assertEquals(1, list.size());
        assertFalse(list.isEmpty());
        assertSame(suspect, list.get(0));
    }

    // TC03: Multiple suspects
    @Test
    public void testMultipleSuspects() {

        SuspectList list = new SuspectList();

        list.add(new Suspect("S001", "ACGT"));
        list.add(new Suspect("S002", "TTAA"));
        list.add(new Suspect("S003", "GGCC"));

        assertEquals(3, list.size());

        assertEquals("S001", list.get(0).getId());
        assertEquals("S002", list.get(1).getId());
        assertEquals("S003", list.get(2).getId());
    }

    // TC04: Initial capacity boundaries
    @Test
    public void testCapacityBoundaries() {

        SuspectList list = new SuspectList();

        for (int i = 0; i < 9; i++) {
            list.add(new Suspect("S" + i, "ACGT"));
        }

        assertEquals(9, list.size());

        list.add(new Suspect("S9", "ACGT"));

        assertEquals(10, list.size());

        list.add(new Suspect("S10", "ACGT"));

        assertEquals(11, list.size());
        assertEquals("S10", list.get(10).getId());
    }

    // TC05: Multiple resizes and data preservation
    @Test
    public void testMultipleResizes() {

        SuspectList list = new SuspectList();

        for (int i = 0; i < 21; i++) {
            list.add(new Suspect("S" + i, "ACGT"));
        }

        assertEquals(21, list.size());

        // Check that all old elements are preserved
        for (int i = 0; i < 21; i++) {
            assertEquals("S" + i, list.get(i).getId());
        }
    }

    // TC06: Negative index
    @Test
    public void testNegativeIndex() {

        SuspectList list = new SuspectList();

        list.add(new Suspect("S001", "ACGT"));

        assertThrows(IndexOutOfBoundsException.class,
                () -> list.get(-1));
    }

    // TC07: Index equal to size
    @Test
    public void testIndexEqualToSize() {

        SuspectList list = new SuspectList();

        list.add(new Suspect("S001", "ACGT"));

        assertThrows(IndexOutOfBoundsException.class,
                () -> list.get(1));
    }

    // TC08: Access empty list
    @Test
    public void testGetFromEmptyList() {

        SuspectList list = new SuspectList();

        assertThrows(IndexOutOfBoundsException.class,
                () -> list.get(0));
    }

    // TC09: Large input
    @Test
    public void testLargeInput() {

        SuspectList list = new SuspectList();

        for (int i = 0; i < 10000; i++) {
            list.add(new Suspect("S" + i, "ACGT"));
        }

        assertEquals(10000, list.size());
        assertEquals("S0", list.get(0).getId());
        assertEquals("S5000", list.get(5000).getId());
        assertEquals("S9999", list.get(9999).getId());
    }
}