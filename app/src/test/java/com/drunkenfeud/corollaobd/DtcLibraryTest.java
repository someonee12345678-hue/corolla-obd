package com.drunkenfeud.corollaobd;

import static org.junit.Assert.*;

import org.junit.Test;

/** Batch CO-2: code input checks and library wording. */
public class DtcLibraryTest {
    @Test public void canary() { System.out.println("CO-2 library tests: canary"); }

    @Test public void normalize_acceptsSpacedAndLowerCase() {
        assertEquals("P0133", CodeInput.normalize("p 0133"));
        assertEquals("P0133", CodeInput.normalize(" P0133 "));
        assertTrue(CodeInput.looksLikeCode(CodeInput.normalize("p 0133")));
    }

    @Test public void looksLikeCode_rejectsBadInput() {
        for (String bad : new String[]{"HELLO", "P013", "P01333", "X0133", "P4133", "", null})
            assertFalse(String.valueOf(bad), CodeInput.looksLikeCode(CodeInput.normalize(bad)));
    }

    @Test public void knownCode_hasSafeWording() {
        String t = DtcLibrary.explain("P0420");
        assertTrue(t.contains("Areas a mechanic may check"));
        assertTrue(t.contains("Do not replace parts based on this code alone"));
    }

    @Test public void unknownCode_saysNotProof() {
        assertNull(DtcLibrary.find("P0999"));
        assertTrue(DtcLibrary.explain("P0999").contains("It does not prove a part has failed"));
    }

    @Test public void toyotaEntries_labelledThirdPartyAndToyotaOnly() {
        String p1300 = DtcLibrary.explain("P1300"), p0505 = DtcLibrary.explain("P0505");
        assertFalse(p1300.contains("Toyota's indexed"));
        assertFalse(p0505.contains("Toyota's indexed"));
        assertTrue(p1300.contains("Toyota-only meaning"));
        assertTrue(p1300.contains("third-party copy, not a Toyota website"));
        assertTrue(p0505.contains("third-party copy, not a Toyota website"));
    }
}
