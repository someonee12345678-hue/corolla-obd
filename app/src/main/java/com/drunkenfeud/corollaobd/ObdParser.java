package com.drunkenfeud.corollaobd;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;

/** Plain-Java OBD-II reply parsing (no Android), so it can be unit tested. Read-only. */
public final class ObdParser {
    private ObdParser() {}

    /** Keeps only hex digits, upper case. Null gives "". */
    public static String hexOnly(String s) {
        return s == null ? "" : s.toUpperCase(Locale.US).replaceAll("[^0-9A-F]", "");
    }

    /** Data after the first "service+pid" header in a hex string, or "" if absent. */
    public static String afterService(String h, int service, String pid) {
        if (h == null) return "";
        String prefix = String.format(Locale.US, "%02X", service) + (pid == null ? "" : pid);
        int i = h.indexOf(prefix);
        return i < 0 ? "" : h.substring(i + prefix.length());
    }

    /** Decodes 4-hex-digit DTC groups; skips 0000; odd or bad input gives an empty list. */
    public static List<String> decodeDtc(String h) {
        List<String> out = new ArrayList<>();
        if (h == null || h.length() % 4 != 0 || !h.matches("[0-9A-F]*")) return out;
        String[] prefix = {"P", "C", "B", "U"};
        for (int i = 0; i + 4 <= h.length(); i += 4) {
            int x = Integer.parseInt(h.substring(i, i + 2), 16), y = Integer.parseInt(h.substring(i + 2, i + 4), 16);
            if (x == 0 && y == 0) continue;
            int sys = (x >> 6) & 3, digit = (x >> 4) & 3;
            out.add(prefix[sys] + digit + String.format(Locale.US, "%02X", ((x & 15) << 8) | y));
        }
        return out;
    }

    /** Decodes a full multi-line adapter reply for mode 03/07/0A (response 43/47/4A), one header per line. */
    public static List<String> decodeDtcResponse(String raw, int responseService) {
        if (raw == null) return new ArrayList<>();
        String service = String.format(Locale.US, "%02X", responseService);
        StringBuilder payload = new StringBuilder();
        boolean responseStarted = false;
        for (String line : raw.toUpperCase(Locale.US).split("\\n")) {
            String h = line.replaceAll("[^0-9A-F]", "");
            if (h.isEmpty()) continue;
            if (h.startsWith(service)) { responseStarted = true; payload.append(h.substring(2)); }
            else if (responseStarted && line.trim().matches("(?i)[0-9a-f ]+")) payload.append(h);
        }
        String data = payload.toString();
        if (data.length() % 4 != 0) data = data.substring(0, data.length() - (data.length() % 4));
        return new ArrayList<>(new LinkedHashSet<>(decodeDtc(data)));
    }

    private static double b(String h, int i) { return Integer.parseInt(h.substring(i * 2, i * 2 + 2), 16); }
    public static double rpm(String h) { return (b(h, 0) * 256 + b(h, 1)) / 4.0; }
    public static double speed(String h) { return b(h, 0); }
    public static double temp(String h) { return b(h, 0) - 40; }
    public static double percent(String h) { return b(h, 0) * 100.0 / 255.0; }
    public static double maf(String h) { return (b(h, 0) * 256 + b(h, 1)) / 100.0; }
    public static double trimFuel(String h) { return (b(h, 0) - 128) * 100.0 / 128.0; }
}
