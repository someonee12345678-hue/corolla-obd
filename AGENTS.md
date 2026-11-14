# Corolla OBD Reader — rules for every builder

Owner: Micah (phone only, plain English). Android app that reads his own 1997 Toyota Corolla
through a Vgate iCar Pro BT 3.0 (ELM327-style, Bluetooth classic). Owner confirmed on 2026-11-14
that the car has OBD-II.

## What the app is
- A **read-only** generic OBD-II reader: engine/emissions computer only (modes 01, 02, 03, 07, 09, 0A).
- Code clearing (mode 04) only after a full report is saved while connected, plus a confirm dialog.
- It does NOT scan ABS, SRS, transmission or body modules and has NO Toyota dealer functions. Never add them.

## Rules
1. Build only the batch you were directed to, exactly as plan/QUEUE.md words it. If the wording leaves a choice, pick the simplest and say so in the PR.
2. Java 17, standard Android SDK only. New logic goes in plain-Java classes with **no android.* imports**, so it can be unit tested with JUnit 4 on the JVM (`app/src/test/java/...`).
3. Every batch adds JUnit tests: one normal-use and one bad-input test per instruction. `gradle :app:testDebugUnitTest` must pass.
4. Never change user-facing safety wording that the Claude review fixed (see docs/CONVERSATION_AND_BUILD_LOG.md Entry 0011) unless the batch says so.
5. Made-up test data only. No real VIN, no personal details, no keys.
6. Never send mode 04 (clear) from tests or from any automatic code path.
7. Don't touch .github/ or AGENTS.md (the gate holds those for the Owner).
8. Repair-manual text: short original summaries only, never copied procedures.
