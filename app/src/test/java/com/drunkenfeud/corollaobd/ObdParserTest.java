package com.drunkenfeud.corollaobd;

import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.List;
import org.junit.Test;

/** Batch CO-1: parser tests with made-up adapter replies. */
public class ObdParserTest {
    private static String data(String reply, String pid) { return ObdParser.afterService(ObdParser.hexOnly(reply), 0x41, pid); }

    @Test public void canary() { System.out.println("CO-1 parser tests: canary"); }

    @Test public void mode01_rpm_speed_temp() {
        assertEquals(1726.0, ObdParser.rpm(data("41 0C 1A F8", "0C")), 0.001);
        assertEquals(60.0, ObdParser.speed(data("41 0D 3C", "0D")), 0.001);
        assertEquals(83.0, ObdParser.temp(data("41 05 7B", "05")), 0.001);
    }

    @Test public void mode01_noData_givesEmpty() {
        assertEquals("", data("NO DATA", "0C"));
        assertEquals("", data("?", "0C"));
        assertEquals("", ObdParser.afterService(null, 0x41, "0C"));
    }

    @Test public void oneCode() {
        assertEquals(Arrays.asList("P0133"), ObdParser.decodeDtcResponse("43 01 33 00 00 00 00", 0x43));
    }

    @Test public void fourCodes_twoLines() {
        String r = "43 01 33 01 71 04 20\n43 05 05 00 00 00 00";
        assertEquals(Arrays.asList("P0133", "P0171", "P0420", "P0505"), ObdParser.decodeDtcResponse(r, 0x43));
    }

    @Test public void sevenCodes_threeLines_noFakeCodes() {
        String r = "43 01 33 01 71 04 20\n43 05 05 13 00 03 00\n43 01 01 00 00 00 00";
        List<String> c = ObdParser.decodeDtcResponse(r, 0x43);
        assertEquals(Arrays.asList("P0133", "P0171", "P0420", "P0505", "P1300", "P0300", "P0101"), c);
        for (String code : c) assertFalse(code.startsWith("C"));
    }

    @Test public void noData_givesNoCodes() {
        assertTrue(ObdParser.decodeDtcResponse("NO DATA", 0x43).isEmpty());
    }

    @Test public void garbage_neverThrows_neverInvents() {
        assertTrue(ObdParser.decodeDtcResponse("43 ZZ", 0x43).isEmpty());
        assertTrue(ObdParser.decodeDtc("ABC").isEmpty());
        assertTrue(ObdParser.decodeDtc("").isEmpty());
        assertTrue(ObdParser.decodeDtc(null).isEmpty());
        assertTrue(ObdParser.decodeDtcResponse("", 0x43).isEmpty());
        assertTrue(ObdParser.decodeDtcResponse(null, 0x43).isEmpty());
        assertEquals("", ObdParser.hexOnly(null));
    }
}
