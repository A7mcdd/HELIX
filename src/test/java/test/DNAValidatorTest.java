package test;

import file.DNAValidator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class DNAValidatorTest {

    // TC01: Valid DNA
    @Test
    public void testValidDNA() {

        assertTrue(DNAValidator.isValidDNA("ACGT"));
        assertTrue(DNAValidator.isValidDNA("AAAA"));
        assertTrue(DNAValidator.isValidDNA("ACGTACGT"));
    }

    // TC02: Invalid characters
    @Test
    public void testInvalidCharacters() {

        assertFalse(DNAValidator.isValidDNA("ACXT"));
        assertFalse(DNAValidator.isValidDNA("AC12"));
        assertFalse(DNAValidator.isValidDNA("AC@T"));
        assertFalse(DNAValidator.isValidDNA("AC GT"));
    }

    // TC03: Empty and null DNA
    @Test
    public void testEmptyDNA() {

        assertFalse(DNAValidator.isValidDNA(""));
        assertFalse(DNAValidator.isValidDNA(null));
        assertFalse(DNAValidator.isValidDNA("   "));
    }

    // TC04: Single character
    @Test
    public void testSingleBase() {

        assertTrue(DNAValidator.isValidDNA("A"));
        assertTrue(DNAValidator.isValidDNA("T"));
        assertFalse(DNAValidator.isValidDNA("X"));
    }

    // TC05: Normalize lowercase and outer spaces
    @Test
    public void testNormalizeDNA() {

        assertEquals("ACGT",
                DNAValidator.normalizeDNA("  acgt  "));

        assertEquals("ACGT",
                DNAValidator.normalizeDNA("AcGt"));

        assertEquals("",
                DNAValidator.normalizeDNA(null));
    }

    // TC06: Invalid character position
    @Test
    public void testInvalidPosition() {

        assertEquals(0,
                DNAValidator.findInvalidPosition("XAGT"));

        assertEquals(2,
                DNAValidator.findInvalidPosition("ACXT"));

        assertEquals(3,
                DNAValidator.findInvalidPosition("ACGX"));

        assertEquals(-1,
                DNAValidator.findInvalidPosition("ACGT"));
    }

    // TC07: Valid IDs
    @Test
    public void testValidId() {

        assertTrue(DNAValidator.isValidId("S001"));
        assertTrue(DNAValidator.isValidId("12345"));
        assertTrue(DNAValidator.isValidId("ID_15"));
        assertTrue(DNAValidator.isValidId("S-001"));
    }

    // TC08: Invalid IDs
    @Test
    public void testInvalidId() {

        assertFalse(DNAValidator.isValidId(""));
        assertFalse(DNAValidator.isValidId(null));
        assertFalse(DNAValidator.isValidId("S 001"));
        assertFalse(DNAValidator.isValidId("S,001"));
    }

    // TC09: Normalize then validate
    @Test
    public void testNormalizationAndValidation() {

        String dna = DNAValidator.normalizeDNA("  aCgT  ");

        assertTrue(DNAValidator.isValidDNA(dna));
    }
}