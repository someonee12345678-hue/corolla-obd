package com.drunkenfeud.corollaobd;

import java.util.Locale;

/** Checks a typed trouble code (plain Java, no Android). */
public final class CodeInput {
    private CodeInput() {}
    /** Upper case with all whitespace removed. Null gives "". */
    public static String normalize(String s) { return s == null ? "" : s.toUpperCase(Locale.US).replaceAll("\\s+", ""); }
    /** True for codes shaped like P0133 (P, C, B or U; 0-3; three hex digits). */
    public static boolean looksLikeCode(String s) { return s != null && s.matches("^[PCBU][0-3][0-9A-F]{3}$"); }
}
