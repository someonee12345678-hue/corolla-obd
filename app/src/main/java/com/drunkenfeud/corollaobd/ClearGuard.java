package com.drunkenfeud.corollaobd;

/**
 * The lock on "Clear codes" (plain Java, no Android). Clearing is allowed only after a full scan
 * report from the current connection and read generation has been saved while still connected.
 * Any new read, connect, disconnect or clear locks it again.
 */
public final class ClearGuard {
    public static final String FULL_REPORT_HEADER = "COROLLA OBD SCAN REPORT";
    private int generation = 0;
    private boolean lastReadFull = false;
    private boolean saved = false;

    /** Any new read (also used for connect, disconnect and clear) locks clearing. */
    public void onRead() { saved = false; lastReadFull = false; generation++; }
    public void onConnect() { onRead(); }
    public void onDisconnect() { onRead(); }
    public void onClearSent() { onRead(); }
    /** The read that just finished was a full scan report. */
    public void onFullReportRead() { lastReadFull = true; }
    public void onReadFailed() { lastReadFull = false; }
    public void onSaveFailed() { saved = false; }

    /** Ticket for a report about to be saved: the current generation if it is a full report, else -1. */
    public int ticket(String report) {
        return lastReadFull && report != null && report.startsWith(FULL_REPORT_HEADER) ? generation : -1;
    }

    /** Records that the report with this ticket was saved; returns whether it unlocks clearing. */
    public boolean onReportSaved(int ticket, boolean connected) {
        saved = ticket >= 0 && ticket == generation && connected;
        return saved;
    }

    public boolean canClear(boolean connected) { return saved && lastReadFull && connected; }

    /** True only if a line of the adapter reply starts with service 44 (clear accepted). */
    public static boolean clearConfirmed(String rawReply) {
        if (rawReply == null) return false;
        for (String line : rawReply.split("[\\r\\n]+")) if (ObdParser.hexOnly(line).startsWith("44")) return true;
        return false;
    }
}
