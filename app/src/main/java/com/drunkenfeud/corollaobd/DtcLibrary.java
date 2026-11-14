package com.drunkenfeud.corollaobd;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/** Small offline, plain-language DTC reference. Text is original summaries, not copied repair-manual procedures. */
public final class DtcLibrary {
    public static final class Entry {
        public final String title, meaning, possibleAreas, nextStep, applicability, source;
        Entry(String title, String meaning, String possibleAreas, String nextStep, String applicability, String source) {
            this.title=title; this.meaning=meaning; this.possibleAreas=possibleAreas;
            this.nextStep=nextStep; this.applicability=applicability; this.source=source;
        }
    }
    private static final Map<String,Entry> CODES;
    static {
        Map<String,Entry> m=new HashMap<>();
        add(m,"P0100","Mass or volume air-flow sensor circuit","The computer detected an electrical or signal problem in the airflow measurement circuit.","Airflow sensor, wiring, connector, or related air-intake issue.");
        add(m,"P0101","Airflow sensor range/performance","The airflow reading did not behave as expected under the conditions checked.","Airflow sensor, wiring, intake leaks/restrictions, or another condition affecting measured air.");
        add(m,"P0102","Airflow sensor circuit low input","The signal was lower than the computer expected.","Sensor power/ground, connector, wiring, sensor, or airflow path.");
        add(m,"P0103","Airflow sensor circuit high input","The signal was higher than the computer expected.","Sensor circuit/wiring, connector, sensor, or airflow path.");
        add(m,"P0105","Manifold pressure/barometric pressure circuit","The computer detected a problem with a pressure-sensor circuit.","Pressure sensor, wiring, connector, or vacuum/air-intake condition.");
        add(m,"P0115","Engine coolant temperature sensor circuit","The coolant-temperature signal circuit did not behave as expected.","Coolant-temperature sensor, connector, wiring, or coolant/engine temperature condition.");
        add(m,"P0117","Coolant-temperature sensor low input","The computer received a low voltage signal from the coolant-temperature circuit.","Sensor circuit, wiring, connector, sensor, or an unusually high coolant temperature.");
        add(m,"P0118","Coolant-temperature sensor high input","The computer received a high voltage signal from the coolant-temperature circuit.","Sensor circuit, wiring, connector, sensor, or an unusually low/cold reading.");
        add(m,"P0120","Throttle/pedal position sensor circuit A","The computer detected a problem with a throttle-position input circuit.","Position sensor, wiring, connector, or throttle linkage/body; exact circuit depends on vehicle design.");
        add(m,"P0125","Coolant temperature too low for closed-loop fuel control","The computer did not see the expected temperature condition within its monitoring period.","Coolant-temperature sensor/circuit, thermostat, or warm-up/cooling-system condition.");
        add(m,"P0130","Oxygen-sensor circuit, Bank 1 Sensor 1","The computer detected a problem in the upstream oxygen-sensor circuit.","Sensor, heater/power/ground circuit, wiring, exhaust leak, or engine mixture issue.");
        add(m,"P0133","Oxygen-sensor slow response, Bank 1 Sensor 1","The upstream oxygen-sensor signal changed more slowly than the computer expected.","Sensor or wiring, exhaust leak, mixture/fuel-control issue, or another condition affecting response.");
        add(m,"P0135","Oxygen-sensor heater circuit, Bank 1 Sensor 1","The computer detected a problem heating the upstream oxygen sensor.","Sensor heater, fuse/power supply, wiring, or connector.");
        add(m,"P0141","Oxygen-sensor heater circuit, Bank 1 Sensor 2","The computer detected a problem heating the downstream oxygen sensor.","Sensor heater, fuse/power supply, wiring, or connector.");
        add(m,"P0171","Fuel mixture too lean, Bank 1","The computer had to add more fuel than its allowed correction range to compensate for a lean reading.","Air/vacuum leak, fuel delivery, airflow measurement, exhaust leak, or oxygen-sensor feedback. The code does not identify a failed part.");
        add(m,"P0172","Fuel mixture too rich, Bank 1","The computer had to reduce fuel more than its allowed correction range.","Fuel delivery/injector, airflow measurement, sensor feedback, or another condition affecting mixture.");
        add(m,"P0300","Random or multiple-cylinder misfire detected","The computer detected uneven combustion affecting one or more cylinders.","Ignition, fuel, air, compression, or wiring; inspect related codes and freeze-frame before parts replacement.");
        add(m,"P0301","Cylinder 1 misfire detected","The computer detected uneven combustion associated with cylinder 1.","Ignition, fuel, compression, air leak, or wiring affecting that cylinder.");
        add(m,"P0302","Cylinder 2 misfire detected","The computer detected uneven combustion associated with cylinder 2.","Ignition, fuel, compression, air leak, or wiring affecting that cylinder.");
        add(m,"P0303","Cylinder 3 misfire detected","The computer detected uneven combustion associated with cylinder 3.","Ignition, fuel, compression, air leak, or wiring affecting that cylinder.");
        add(m,"P0304","Cylinder 4 misfire detected","The computer detected uneven combustion associated with cylinder 4.","Ignition, fuel, compression, air leak, or wiring affecting that cylinder.");
        add(m,"P0325","Knock sensor circuit, Bank 1","The computer detected an electrical issue in the knock-sensor circuit.","Sensor, connector, wiring, or mounting/engine condition.");
        add(m,"P0335","Crankshaft position sensor circuit A","The computer detected a missing or unexpected crankshaft-position signal.","Sensor, wiring, connector, reluctor/timing component, or power/ground.");
        add(m,"P0401","Exhaust-gas recirculation flow insufficient","The computer did not detect the expected EGR flow during its test.","EGR passage/valve, control circuit, vacuum supply, or related sensor; confirm this system is fitted to this exact vehicle.");
        add(m,"P0420","Catalyst-system efficiency below threshold, Bank 1","The computer's catalyst-monitor test did not meet its expected efficiency threshold.","Exhaust leaks, oxygen-sensor data, engine misfire/fuel issues, or catalytic converter condition; the code alone does not prove the converter failed.");
        add(m,"P0440","Evaporative-emissions system malfunction","The computer detected a problem during an evaporative-fuel-vapor system check.","Fuel cap/seal, hoses, vent/purge components, wiring, or leak-test components.");
        add(m,"P0441","Evaporative purge flow incorrect","The purge flow did not match what the computer expected.","Purge valve/control, hoses, wiring, or related vapor-system components.");
        add(m,"P0446","Evaporative vent-control circuit/system","The computer detected a fault in the vapor-system vent control/test.","Vent valve, wiring, connector, blockage, or related vapor-system component.");
        add(m,"P0500","Vehicle speed sensor signal","The computer did not receive the expected vehicle-speed signal.","Speed sensor/signal, wiring, connector, or related instrument/ECU circuit.");
        m.put("P1300",new Entry("Toyota-specific igniter circuit code","A third-party-hosted copy of a manual indexed for a 1997 Corolla DX 1.8L describes P1300 as an igniter-circuit malfunction. The source page has not been independently verified, so treat this as a reference lead, not a confirmed diagnosis.","Areas a mechanic may check include ignition signal wiring and related circuits. This code does not say which part, if any, has failed.","Do not replace parts based on this code alone. Save the code and freeze-frame, note symptoms, and have the Toyota procedure for your exact engine followed.","Toyota-only meaning. Reference found for a 1997 Corolla DX 1.8L only. It may not apply to a 1.6L engine, other trims, or a car sold in another market. Check your VIN and under-hood label.","Reference (third-party copy, not a Toyota website — verify for your exact car): https://charm.li/Toyota/1997/Corolla%20DX%20Sedan%204-Door%20L4-1762cc%201.8L%20DOHC%20MFI/Repair%20and%20Diagnosis/A%20L%20L%20%20Diagnostic%20Trouble%20Codes%20%28%20DTC%20%29/Testing%20and%20Inspection/P%20Code%20Charts/P1300/"));
        m.put("P0505",new Entry("Idle-control system malfunction","The basic code meaning is an idle-speed control fault. A third-party reference page exists for a 1997 Corolla CE 1.6L, but this app has not confirmed that page applies to your car.","Areas a mechanic may check include idle-control circuits, air leaks, throttle body, or related wiring. This code does not say which part, if any, has failed.","Do not replace parts based on this code alone. Save the code and freeze-frame, note symptoms, and use the Toyota manual for your engine and market.","Reference found for a 1997 Corolla CE 1.6L only. It may not apply to your car; verify by VIN, engine, trim, and original sales market.","Reference (third-party copy, not a Toyota website — verify for your exact car): https://workshop-manuals.com/toyota/corolla_ce_sedan_4-door/l4-1587cc_1.6l_dohc_mfi/powertrain_management/computers_and_control_systems/idle_speed/throttle_actuator_electronic/component_information/testing_and_inspection/diagnostic_trouble_code_tests_and_associated_procedures/"));
        CODES=Collections.unmodifiableMap(m);
    }
    private DtcLibrary() {}
    private static void add(Map<String,Entry> m,String code,String title,String meaning,String areas) {
        m.put(code,new Entry(title,meaning,areas,"Do not replace parts based on this code alone. Save the code and freeze-frame, note any symptoms, and have the Toyota procedure for your exact engine followed.","General OBD-II description; not a confirmed Toyota-specific procedure for every 1997 Corolla.","Reference: general SAE code meaning (no vehicle-specific source)."));
    }
    public static Entry find(String code) { return CODES.get(code==null?"":code.trim().toUpperCase(java.util.Locale.US)); }
    public static String explain(String code) {
        Entry e=find(code);
        if(e==null) return code+" — No verified plain-language entry is included yet. The number is a diagnostic clue; save it and confirm the exact engine/market service information. It does not prove a part has failed.";
        return code+" — "+e.title+"\nWhat it means: "+e.meaning+"\nAreas a mechanic may check. This code does not say which part, if any, has failed: "+e.possibleAreas+"\nSuggested next step: "+e.nextStep+"\nApplicability: "+e.applicability+"\n"+e.source;
    }
}
