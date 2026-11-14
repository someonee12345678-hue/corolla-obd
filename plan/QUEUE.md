# Corolla OBD Reader — build queue

Source: v0.1.4-alpha (ChatGPT, 2026-11-12), which already applies the Claude review
(COROLLA_OBD_CLAUDE_REVIEW_v0.1.3_2026-11-12). What was missing: it was never compiled
or tested. These batches add the tests the review asked for, then hand the APK to the Owner
for a read-only car test.

Batch status is tracked by `Directed: CO-<n>` issues. A batch is merged when its test class
exists on main in app/src/test/java/com/drunkenfeud/corollaobd/.

## Batch CO-1: parser class and tests
Test class: `ObdParserTest`. Build only after: nothing.
1. Add `testImplementation 'junit:junit:4.13.2'` to app/build.gradle dependencies (create the block if missing).
2. Create `app/src/main/java/com/drunkenfeud/corollaobd/ObdParser.java` (public final class, no android imports) with public static methods moved unchanged in behaviour from MainActivity: `hexOnly(String)`, `afterService(String hex,int service,String pid)`, `decodeDtc(String hex)`, `decodeDtcResponse(String raw,int responseService)`, and the value decoders `rpm`, `speed`, `temp`, `percent`, `maf`, `trimFuel` (taking the data hex string). MainActivity must call ObdParser instead of its own copies, and its private copies are removed.
3. Tests for Mode 01: reply `41 0C 1A F8` gives rpm 1726.0; `41 0D 3C` gives speed 60; `41 05 7B` gives temp 83; "NO DATA" and "?" give an empty afterService result.
4. Tests for stored codes on ISO 9141 / J1850 style replies (each line `43` + 3 codes, CR-separated, padded with 0000): 1 code (`43 01 33 00 00 00 00`) gives [P0133]; 4 codes over 2 lines gives exactly those 4; 7 codes over 3 lines gives exactly those 7 with no fake C0/43-derived codes; "NO DATA" gives an empty list.
5. Test that garbage (`43 ZZ`, odd-length hex, empty string, null-safe where the method allows) never throws and never invents a code.
Canary line in PR: `CO-1 parser tests: <passed>/<total>`.

## Batch CO-2: code library and input checks
Test class: `DtcLibraryTest`. Build only after: CO-1.
1. Create `app/src/main/java/com/drunkenfeud/corollaobd/CodeInput.java` with `public static String normalize(String)` (uppercase, remove all whitespace) and `public static boolean looksLikeCode(String)` (matches `^[PCBU][0-3][0-9A-F]{3}$`). MainActivity's manual lookup uses them; keep the existing message "That does not look like a trouble code. Codes look like P0133."
2. Test: "p 0133", " P0133 " normalize to "P0133" and pass; "HELLO", "P013", "P01333", "X0133" fail.
3. Test: `DtcLibrary.explain("P0420")` contains "Areas a mechanic may check" and "Do not replace parts based on this code alone".
4. Test: an unknown valid code (e.g. "P0999" if not in the library) contains "It does not prove a part has failed".
5. Test: P1300 and P0505 text contains no "Toyota's indexed"; P1300 says it is a Toyota-only meaning; references for those two say "third-party copy, not a Toyota website".
Canary line: `CO-2 library tests: <passed>/<total>`.

## Batch CO-3: clear-codes guard
Test class: `ClearGuardTest`. Build only after: CO-2.
1. Create `app/src/main/java/com/drunkenfeud/corollaobd/ClearGuard.java` holding the state now in MainActivity fields reportSaved, lastReportIsFull, reportGeneration (methods: `onRead()`, `onConnect()`, `onDisconnect()`, `onReportSaved(String report,int generation)`, `canClear(boolean connected)`, `onClearSent()`, and static `clearConfirmed(String rawReply)` = reply contains service 44). MainActivity uses it; behaviour must stay the same or stricter.
2. Test: a saved report that starts with "COROLLA OBD SCAN REPORT" from the current generation, while connected, allows clearing.
3. Test: a single-screen report, a report from an older generation, a new read after saving, a disconnect, or a reconnect each block clearing.
4. Test: `clearConfirmed("44")` true; `"NO DATA"`, `"7F 04 22"`, empty → false.
5. Test: after `onClearSent()`, clearing is blocked again until a new full report is saved.
Canary line: `CO-3 guard tests: <passed>/<total>`.

## After CO-3 (Owner, read-only car test)
The builder emails the Owner: install CorollaOBD_Latest.apk from the repo's "latest" release, connect the iCar Pro with the engine running, open Dashboard and Trouble codes, save a report. Do not use Clear codes. Send the saved report back.
