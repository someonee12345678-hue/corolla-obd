# Compatibility references used for this target

- Vgate iCar Pro product support lists SAE J1850 VPW and ISO 9141-2 among its OBD-II protocols: https://www.vgatemall.com/products-detail/i-9/
- Toyota Corolla 1997 service information describes a DLC3 configuration using SAE J1850 variable pulse width on the referenced configuration: https://workshop-manuals.com/toyota/corolla_ce_sedan_4-door/l4-1587cc_1.6l_dohc_mfi/powertrain_management/computers_and_control_systems/data_link_connector/component_information/diagrams/page_2525/
- OBDLink vehicle compatibility table distinguishes country of original sale and reports Canada from model year 1998: https://www.obdlink.com/obd-ii-compliant-vehicles/

These sources establish plausible protocol coverage, not a verified match for this particular car. The vehicle's original sale market, ECU, DLC wiring, and adapter variant have not been confirmed. Test the actual car before treating support as established.

## Feature comparison and Toyota dealer tools (reviewed 2026-11-12)

- BlueDriver Canada shop/catalog: https://ca.bluedriver.com/collections/shop-all
- BlueDriver official compatibility and supported-systems information: https://www.bluedriver.com/vehicle-coverage
- OBD Fusion product features: https://www.obdsoftware.net/software/obdfusion
- OBD Fusion supported adapters and Toyota enhanced diagnostics: https://www.obdsoftware.net/software/obdfusion/android
- OBD Fusion Toyota Enhanced Diagnostics add-on: https://www.obdsoftware.net/software/toyota-enhanced-diagnostics
- Toyota Technical Information System / Techstream: https://techinfo.toyota.com/

Comparison summary: BlueDriver advertises code reading/clearing, enhanced systems where supported, live data, freeze frame, Mode 6, readiness/smog checks, repair reports and service information/functions. OBD Fusion advertises codes, live data and customizable gauges, CSV logging/graphing, readiness, Mode 05/06 tests, vehicle identifiers, trip/maps, and optional Toyota enhanced diagnostics. Feature support depends on vehicle, adapter, edition, and add-on. This alpha independently implements only the standard OBD functions listed in README and the guide. It does not copy the vendors' proprietary repair content or Toyota PID databases. The Toyota dealer path uses Toyota-specific software and compatible J2534 hardware; it is not enabled by this project or the Vgate ELM adapter.


## Offline DTC lookup references added in v0.1.3-alpha (reviewed 2026-11-12)

- Official Toyota TIS (repair manuals, technical information and Techstream): https://techinfo.toyota.com/
- Toyota TIS information on repair publications and earlier printed service manuals: https://techinfo.toyota.com/techInfoPortal/appmanager/t3/ti?_nfpb=true&_pageLabel=ti_tech_training
- Indexed 1997 Corolla DX 1.8L P1300 page (third-party-hosted copy of manual content, not a Toyota website; source/applicability unverified for this car): https://charm.li/Toyota/1997/Corolla%20DX%20Sedan%204-Door%20L4-1762cc%201.8L%20DOHC%20MFI/Repair%20and%20Diagnosis/A%20L%20L%20%20Diagnostic%20Trouble%20Codes%20%28%20DTC%20%29/Testing%20and%20Inspection/P%20Code%20Charts/P1300/
- Indexed 1997 Corolla CE 1.6L P0505 procedure (third-party hosted manual content; check exact engine/VIN): https://workshop-manuals.com/toyota/corolla_ce_sedan_4-door/l4-1587cc_1.6l_dohc_mfi/powertrain_management/computers_and_control_systems/idle_speed/throttle_actuator_electronic/component_information/testing_and_inspection/diagnostic_trouble_code_tests_and_associated_procedures/
- Toyota 1997 Corolla DX on-board diagnostic description (indexed manual page): https://charm.li/Toyota/1997/Corolla%20DX%20Sedan%204-Door%20L4-1762cc%201.8L%20DOHC%20MFI/Repair%20and%20Diagnosis/Powertrain%20Management/Transmission%20Control%20Systems/Testing%20and%20Inspection/Initial%20Inspection%20and%20Diagnostic%20Overview/Description%20of%20On-Board%20Diagnostics/

Code text inside the app is concise original explanatory summary. It is not a reproduction of full service-manual diagnostic charts. Generic code descriptions are not specific confirmation for this exact Corolla.


## v0.1.4 source-label correction

In-app Toyota references use: “Reference (third-party copy, not a Toyota website — verify for your exact car).” Generic entries use: “Reference: general SAE code meaning (no vehicle-specific source).” Generic descriptions are original plain-language summaries and are not certified against a paid SAE J2012 table.
