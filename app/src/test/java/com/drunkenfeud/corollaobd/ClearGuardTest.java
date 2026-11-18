package com.drunkenfeud.corollaobd;

import static org.junit.Assert.*;

import org.junit.Test;

/** Batch CO-3: the lock on Clear codes. Never sends anything to a car. */
public class ClearGuardTest {
    private static final String FULL = "COROLLA OBD SCAN REPORT\nDate: made-up\n";

    private static ClearGuard savedFull() {
        ClearGuard g = new ClearGuard();
        g.onRead(); g.onFullReportRead();
        assertTrue(g.onReportSaved(g.ticket(FULL), true));
        return g;
    }

    @Test public void canary() { System.out.println("CO-3 guard tests: canary"); }

    @Test public void fullReportSavedWhileConnected_allowsClear() {
        assertTrue(savedFull().canClear(true));
    }

    @Test public void startsLocked() { assertFalse(new ClearGuard().canClear(true)); }

    @Test public void singleScreenReport_blocks() {
        ClearGuard g = new ClearGuard();
        g.onRead(); g.onFullReportRead();
        assertFalse(g.onReportSaved(g.ticket("LIVE ENGINE READINGS\n"), true));
        assertFalse(g.canClear(true));
    }

    @Test public void staleOrInvalidated_blocks() {
        ClearGuard g = new ClearGuard(); g.onRead(); g.onFullReportRead();
        int old = g.ticket(FULL); g.onRead();
        assertFalse(g.onReportSaved(old, true));
        ClearGuard a = savedFull(); a.onRead(); assertFalse(a.canClear(true));
        ClearGuard b = savedFull(); b.onDisconnect(); assertFalse(b.canClear(true));
        ClearGuard c = savedFull(); c.onConnect(); assertFalse(c.canClear(true));
        assertFalse(savedFull().canClear(false));
        ClearGuard d = new ClearGuard(); d.onRead(); d.onFullReportRead();
        assertFalse(d.onReportSaved(d.ticket(FULL), false));
    }

    @Test public void clearConfirmed_onlyOnService44() {
        assertTrue(ClearGuard.clearConfirmed("44"));
        assertTrue(ClearGuard.clearConfirmed("SEARCHING...\n44"));
        assertFalse(ClearGuard.clearConfirmed("NO DATA"));
        assertFalse(ClearGuard.clearConfirmed("7F 04 22"));
        assertFalse(ClearGuard.clearConfirmed(""));
        assertFalse(ClearGuard.clearConfirmed(null));
    }

    @Test public void afterClear_lockedUntilNewFullReport() {
        ClearGuard g = savedFull(); g.onClearSent();
        assertFalse(g.canClear(true));
        g.onRead(); g.onFullReportRead();
        assertTrue(g.onReportSaved(g.ticket(FULL), true));
        assertTrue(g.canClear(true));
    }
}
