package com.drunkenfeud.corollaobd;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Local-only generic OBD-II reader for ELM-compatible Bluetooth SPP adapters. */
public final class MainActivity extends Activity {
    private static final int REQ_BT = 410;
    private static final UUID SPP = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private BluetoothAdapter bt;
    private BluetoothSocket socket;
    private InputStream in;
    private OutputStream out;
    private Spinner devices;
    private LinearLayout screenContent;
    private final List<BluetoothDevice> pairedDevices = new ArrayList<>();
    private TextView state, dashboard, results, advice;
    private TrendView trend;
    private Button connectButton, trendButton;
    private volatile boolean trendRunning = false;
    private String protocol = "not connected";
    private String lastReport = "No scan has been saved yet.";
    private boolean reportSaved = false;
    private boolean lastReportIsFull = false;
    private String reportBeingSaved = "";
    private boolean pendingReportIsFull = false;
    private int reportGeneration = 0;
    private int pendingReportGeneration = -1;
    private final List<String> reportSections = new ArrayList<>();

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        bt = BluetoothAdapter.getDefaultAdapter();
        buildUi();
        if (bt == null) { setState("This phone has no Bluetooth adapter."); return; }
        refreshPairedDevices();
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout shell = new LinearLayout(this); shell.setOrientation(LinearLayout.VERTICAL); shell.setPadding(dp(16),dp(16),dp(16),dp(24));
        shell.setBackgroundColor(0xfff2f6f3); scroll.addView(shell); setContentView(scroll);
        TextView title = text("Corolla OBD Reader",25,true); shell.addView(title);
        shell.addView(text("Phone-based engine and emissions reader for your 1997 Corolla and Vgate iCar Pro.",14,false));
        state = text("Not connected. Pair the adapter in Android Bluetooth settings first.",14,true); state.setPadding(0,dp(8),0,dp(8)); shell.addView(state);
        devices = new Spinner(this); shell.addView(devices,match());
        LinearLayout connectRow = new LinearLayout(this); connectRow.setOrientation(LinearLayout.HORIZONTAL);
        Button refresh = button("Refresh paired devices"); refresh.setOnClickListener(v -> refreshPairedDevices()); connectRow.addView(refresh,new LinearLayout.LayoutParams(0,dp(48),1));
        connectButton = button("Connect"); connectButton.setOnClickListener(v -> connectOrDisconnect()); connectRow.addView(connectButton,new LinearLayout.LayoutParams(0,dp(48),1)); shell.addView(connectRow);
        screenContent = new LinearLayout(this); screenContent.setOrientation(LinearLayout.VERTICAL); screenContent.setPadding(0,dp(12),0,0); shell.addView(screenContent,match());
        showMenu();
    }
    private void showMenu(){
        screenContent.removeAllViews();
        screenContent.addView(text("Choose a screen",21,true));
        screenContent.addView(text("Each menu groups related readings and tools.",14,false));
        String[][] items={{"Dashboard","dashboard"},{"Live data & graph","live"},{"Trouble codes","codes"},{"Emission tests","emissions"},{"ECU identifiers","ecu"},{"Data recording & reports","reports"},{"Acceleration & statistics","tests"},{"All sensors","sensors"},{"Toyota modules","toyota"},{"Connection help","help"}};
        for(int i=0;i<items.length;i+=2){LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);for(int j=i;j<Math.min(i+2,items.length);j++){final String key=items[j][1];Button b=button(items[j][0]);b.setOnClickListener(v->showScreen(key));row.addView(b,new LinearLayout.LayoutParams(0,dp(64),1));}screenContent.addView(row);}
        card(screenContent,"What this alpha can read","Standard engine/emissions data only, when reported by the ECU. Toyota module names are shown separately so unsupported dealer functions are not mistaken for working scans.");
    }
    private void showScreen(String key){
        if(trendRunning){trendRunning=false;}
        screenContent.removeAllViews();Button back=button("‹ Main menu");back.setOnClickListener(v->showMenu());screenContent.addView(back);
        String title;
        switch(key){
            case "dashboard": title="Dashboard";screenContent.addView(text(title,21,true));card(screenContent,"At a glance","Live values are supplied by the car computer. They are clues, not a mechanic's diagnosis.");Button db=button("Refresh dashboard");db.setOnClickListener(v->runObd(this::readDashboard));screenContent.addView(db);dashboard=text("Live readings will appear here.",15,false);screenContent.addView(dashboard);trend=new TrendView(this);screenContent.addView(trend,new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,dp(170)));trendButton=button("Start live RPM/speed trend");trendButton.setOnClickListener(v->toggleTrend());screenContent.addView(trendButton);break;
            case "live": title="Live data & graph";screenContent.addView(text(title,21,true));card(screenContent,"Common engine sensors","Refresh to read the supported standard sensors. The rolling graph records RPM and speed while open; it does not keep a background trip log.");Button live=button("Read selected standard readings");live.setOnClickListener(v->runObd(this::readDashboard));screenContent.addView(live);dashboard=text("No live readings yet.",15,false);screenContent.addView(dashboard);trend=new TrendView(this);screenContent.addView(trend,new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,dp(170)));trendButton=button("Start / stop RPM and speed graph");trendButton.setOnClickListener(v->toggleTrend());screenContent.addView(trendButton);screenContent.addView(text("Available values depend on the Corolla's ECU. Manufacturer-only sensors are not included in this alpha.",14,false));break;
            case "codes": title="Trouble codes";screenContent.addView(text(title,21,true));card(screenContent,"Look up a code","Enter a code for an offline plain-language explanation. Toyota procedure notes are marked with their year/engine scope. A code does not prove a part failed.");EditText codeInput=new EditText(this);codeInput.setSingleLine(true);codeInput.setHint("Example: P0133");codeInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);screenContent.addView(codeInput,match());Button lookup=button("Explain this code");lookup.setOnClickListener(v->{String code=codeInput.getText().toString().trim().toUpperCase(Locale.US).replaceAll("\\s+","");if(!code.matches("^[PCBU][0-3][0-9A-F]{3}$")){results.setText("That does not look like a trouble code. Codes look like P0133.");return;}results.setText(DtcLibrary.explain(code));});screenContent.addView(lookup);Button scan=button("Read stored, pending and permanent codes");scan.setOnClickListener(v->runObd(this::readCodes));screenContent.addView(scan);Button frame=button("Read freeze-frame snapshot");frame.setOnClickListener(v->runObd(this::readFreezeFrame));screenContent.addView(frame);Button clear=button("Clear codes (erases evidence)");clear.setOnClickListener(v->confirmClear());screenContent.addView(clear);results=text("Code explanations are an offline starter reference, not a complete Toyota dealer database.",15,false);screenContent.addView(results);screenContent.addView(text("The clear action stays blocked until a full report is saved, then shows another confirmation.",14,false));break;
            case "emissions": title="Emission tests";screenContent.addView(text(title,21,true));card(screenContent,"Readiness checks","Shows whether the car reports its emissions self-checks as complete. A battery disconnect or code clear may make monitors show not ready.");Button ready=button("Read readiness status");ready.setOnClickListener(v->runObd(this::readReadiness));screenContent.addView(ready);Button oxygen=button("Read oxygen-sensor test results (Mode 05)");oxygen.setOnClickListener(v->runObd(()->readTestMode("05","45","OXYGEN-SENSOR TEST RESULTS","The ECU may not support this older test mode. Results are self-test data, not a pass/fail inspection.")));screenContent.addView(oxygen);Button monitor=button("Read onboard monitor results (Mode 06)");monitor.setOnClickListener(v->runObd(()->readTestMode("06","46","ONBOARD MONITOR TEST RESULTS","The ECU may return raw monitor IDs and values that need a vehicle-specific reference to interpret. Missing data is not a failed test.")));screenContent.addView(monitor);results=text("Emission-test results will appear here.",15,false);screenContent.addView(results);screenContent.addView(text("These are ECU self-checks. They are not a provincial inspection certificate and do not measure exhaust gases.",14,false));break;
            case "ecu": title="ECU identifiers";screenContent.addView(text(title,21,true));card(screenContent,"Engine computer","This alpha requests standard engine ECU information such as VIN, calibration ID, and calibration verification number when the car provides them.");Button info=button("Read VIN and ECU identifiers");info.setOnClickListener(v->runObd(this::readVehicleInfo));results=text("Vehicle information will appear here.",15,false);screenContent.addView(info);screenContent.addView(results);screenContent.addView(text("A 1997 Corolla may not provide newer standardized identifiers. No response means not reported.",14,false));break;
            case "toyota": title="Toyota module scan";screenContent.addView(text(title,21,true));screenContent.addView(text("This app does NOT scan ABS, airbag (SRS), transmission or body modules, and has NO Toyota dealer functions.",16,true));card(screenContent,"Current coverage","Only the standard engine/emissions computer is read. Toyota dealer tools (Techstream) are needed for anything else.");results=text("Current support: NOT VERIFIED / NOT IMPLEMENTED",16,true);screenContent.addView(results);for(String module:new String[]{"Engine / emissions — standard OBD requests available","ABS / brake control — not scanned","SRS / airbags — not scanned","Automatic transmission — not scanned","Body / immobilizer / keys — not scanned","Active tests, utility resets, ECU programming — not available"})screenContent.addView(text("• "+module,15,false));break;
            case "reports": title="Data recording & reports";screenContent.addView(text(title,21,true));card(screenContent,"Save a scan","A report combines codes, readiness, freeze-frame, vehicle information, and current live readings in a text file you can show a mechanic.");Button save=button("Create and save full scan report");save.setOnClickListener(v->saveReport());screenContent.addView(save);results=text("A report has not been created in this session.",15,false);screenContent.addView(results);screenContent.addView(text("The first alpha does not keep an in-app trip archive or upload data to Drive automatically. Choose where Android saves the report.",14,false));break;
            case "tests": title="Acceleration & statistics";screenContent.addView(text(title,21,true));screenContent.addView(text("These reference-app features are not implemented in this alpha. Acceleration testing requires driving and must not be operated from a phone while moving. A later safe version would need hands-free recording and a parked review screen.",15,false));screenContent.addView(text("Statistics also require saved trip history, which this alpha does not yet keep.",14,false));break;
            case "sensors": title="All sensors";screenContent.addView(text(title,21,true));card(screenContent,"Standard sensor list","This is the current standard list the app requests. A sensor may say not reported if this Corolla does not provide that value.");Button all=button("Read standard engine sensors");all.setOnClickListener(v->runObd(this::readDashboard));screenContent.addView(all);dashboard=text("No sensor values loaded.",15,false);screenContent.addView(dashboard);for(String n:new String[]{"Engine speed (RPM)","Vehicle speed","Coolant temperature","Intake-air temperature","Throttle position","Calculated engine load","Mass airflow","Short-term fuel trim","Adapter voltage"})screenContent.addView(text("• "+n,15,false));screenContent.addView(text("Full sensor selection, manufacturer-specific PIDs, and dozens of ECU channels shown by the reference app are not available yet.",14,false));break;
            default: title="Connection help";screenContent.addView(text(title,21,true));card(screenContent,"Check the car first","Before connecting, inspect the under-hood emissions-control label for the words ‘OBD II’. The model year and original sales market are unknown, so eligibility for this standard reader has not been confirmed. If the label is missing or unclear, pause and verify compatibility before trying the adapter.");card(screenContent,"Pair the adapter","Pair ANDROID-VLINK in Android Bluetooth settings, return here, tap Refresh paired devices, select it, then tap Connect. Turn ignition ON for a scan. Start the engine only when needed for running live readings, with the car safely parked.");screenContent.addView(text("The app tries automatic protocol detection and standard fallbacks. If it cannot connect, that does not by itself prove the car is faulty; adapter, connector, ECU, or market configuration may be the cause.",14,false));break;
        }
    }
    private void card(LinearLayout root,String head,String body) {
        TextView h=text(head,18,true); h.setPadding(0,dp(18),0,dp(3)); root.addView(h); root.addView(text(body,14,false));
    }
    private TextView text(String s,int size,boolean bold) { TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(0xff172522); if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD); t.setPadding(0,dp(5),0,dp(5)); return t; }
    private Button button(String s) { Button b=new Button(this); b.setText(s); return b; }
    private LinearLayout.LayoutParams match(){return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT);}
    private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+0.5f);}

    private boolean hasBtPermission() {
        return Build.VERSION.SDK_INT < 31 || checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)==PackageManager.PERMISSION_GRANTED;
    }
    private void requestBtPermission() { if(Build.VERSION.SDK_INT>=31 && !hasBtPermission()) requestPermissions(new String[]{Manifest.permission.BLUETOOTH_CONNECT},REQ_BT); }
    @Override public void onRequestPermissionsResult(int req,String[] p,int[] g){super.onRequestPermissionsResult(req,p,g); if(req==REQ_BT){if(g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED)refreshPairedDevices();else setState("Bluetooth permission is needed to connect to your paired adapter.");}}

    private void refreshPairedDevices() {
        if(bt==null)return; if(!hasBtPermission()){requestBtPermission();return;}
        List<String> labels=new ArrayList<>(); pairedDevices.clear();
        try { for(BluetoothDevice d:bt.getBondedDevices()) { pairedDevices.add(d); labels.add(d.getName()+"  •  "+d.getAddress()); } }
        catch(SecurityException e){requestBtPermission();return;}
        if(labels.isEmpty()) labels.add("No paired adapters — pair ANDROID-VLINK in Bluetooth settings");
        devices.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,labels));
    }
    private void connectOrDisconnect(){
        if(socket!=null&&socket.isConnected()){disconnect();return;}
        if(!hasBtPermission()){requestBtPermission();return;}
        int pos=devices.getSelectedItemPosition();
        try {
            if(pos<0||pos>=pairedDevices.size()){setState("Pair ANDROID-VLINK in Android settings, then refresh the list.");return;}
            BluetoothDevice dev=pairedDevices.get(pos); connectButton.setEnabled(false); setState("Connecting to "+dev.getName()+"…");
            worker.execute(()->{
                try {
                    BluetoothSocket s;
                    try { s=dev.createRfcommSocketToServiceRecord(SPP); s.connect(); }
                    catch(Exception secure){ s=dev.createInsecureRfcommSocketToServiceRecord(SPP); s.connect(); }
                    socket=s; in=s.getInputStream(); out=s.getOutputStream();
                    String init=initAdapter();
                    String msg="Connected. Protocol: "+protocol+". Adapter reply: "+trim(init);
                    runOnUiThread(()->{connectButton.setEnabled(true);connectButton.setText("Disconnect");setState(msg);});
                } catch(Exception e){disconnectQuiet();runOnUiThread(()->{connectButton.setEnabled(true);setState("Connection failed: "+e.getMessage()+". Check pairing, ignition ON, and adapter seated firmly.");});}
            });
        }catch(SecurityException e){requestBtPermission();}
    }
    private String initAdapter() throws Exception {
        StringBuilder all=new StringBuilder();
        for(String c:new String[]{"ATZ","ATE0","ATL0","ATS0","ATH0","ATSP0"}) all.append(command(c));
        String test=command("0100");
        if(!test.toUpperCase(Locale.US).contains("41")) {
            // Older Corolla variants can use VPW or ISO 9141; also try common OBD-II protocol choices.
            String[] candidates={"2","3","4","5","6","7","8","9","1"}; boolean ok=false;
            for(String p:candidates){ command("ATSP"+p); String r=command("0100"); if(r.toUpperCase(Locale.US).contains("41")){protocol=protocolName(p);ok=true;test=r;break;} }
            if(!ok) protocol="not detected; tried auto + standard protocols";
        } else protocol="automatic protocol detected by adapter";
        all.append(test); return all.toString();
    }
    private String protocolName(String p){switch(p){case"2":return"SAE J1850 VPW";case"3":return"ISO 9141-2";case"4":return"ISO 14230 slow";case"5":return"ISO 14230 fast";default:return"OBD protocol "+p;}}
    private synchronized String command(String cmd) throws Exception {
        if(socket==null||!socket.isConnected())throw new IllegalStateException("Not connected");
        out.write((cmd+"\r").getBytes(StandardCharsets.US_ASCII));out.flush();
        StringBuilder b=new StringBuilder(); long end=System.currentTimeMillis()+5000;
        while(System.currentTimeMillis()<end){
            if(in.available()>0){int c=in.read();if(c<0)break;if(c=='>' )break;if(c=='\r')b.append('\n');else if(c!='\n')b.append((char)c);}
            else Thread.sleep(20);
        }
        return b.toString().trim();
    }
    private void runObd(ObdTask task){
        if(socket==null||!socket.isConnected()){setState("Connect the paired adapter first.");return;}
        setState("Reading vehicle data… keep the car safely parked.");
        reportSaved=false;lastReportIsFull=false;reportGeneration++;
        worker.execute(()->{try{String report=task.run();lastReport=report;runOnUiThread(()->{if(report.startsWith("LIVE ENGINE READINGS")&&dashboard!=null)dashboard.setText(report);else if(results!=null)results.setText(report);setState("Read complete. Save a new full report before clearing any codes.");});}catch(Exception e){runOnUiThread(()->setState("Read failed: "+e.getMessage()));}});
    }
    private interface ObdTask {String run() throws Exception;}
    private void toggleTrend(){
        if(trendRunning){trendRunning=false;trendButton.setText("Start live trend (RPM and speed)");setState("Live trend stopped.");return;}
        if(socket==null||!socket.isConnected()){setState("Connect the paired adapter first.");return;}
        trend.clear();trendRunning=true;trendButton.setText("Stop live trend");setState("Recording live trend. Keep the car parked safely.");
        worker.execute(()->{try{while(trendRunning){String rr=command("010C"),ss=command("010D");String rh=afterService(hexOnly(rr),0x41,"0C"),sh=afterService(hexOnly(ss),0x41,"0D");if(rh.length()>=4&&sh.length()>=2){double rv=rpm(rh),sv=speed(sh);trend.addPoint(rv,sv);runOnUiThread(()->dashboard.setText(String.format(Locale.US,"Engine speed: %.0f rpm\nRoad speed: %.0f km/h\nLive values update about every 2 seconds.",rv,sv)));}Thread.sleep(1500);}}catch(Exception e){runOnUiThread(()->setState("Live trend stopped: "+e.getMessage()));}finally{trendRunning=false;runOnUiThread(()->trendButton.setText("Start live trend (RPM and speed)"));}});
    }
    private String readDashboard() throws Exception {
        StringBuilder r=new StringBuilder("LIVE ENGINE READINGS\n");
        addPid(r,"Engine speed","010C",this::rpm,"rpm"); addPid(r,"Road speed","010D",this::speed,"km/h");
        addPid(r,"Coolant temperature","0105",this::temp,"°C"); addPid(r,"Intake air temperature","010F",this::temp,"°C");
        addPid(r,"Throttle position","0111",this::percent,"%"); addPid(r,"Engine load","0104",this::percent,"%");
        addPid(r,"Mass airflow","0110",this::maf,"g/s"); addPid(r,"Fuel trim, bank 1 short term","0106",this::trimFuel,"%");
        String volts=command("ATRV"); r.append("Adapter voltage: ").append(volts.isEmpty()?"not reported":volts).append("\n");
        return explain("These are sensor readings reported by the engine computer. Compare changing values with a mechanic’s guidance; one reading by itself is not a diagnosis.",r.toString());
    }
    private void addPid(StringBuilder b,String name,String cmd,ValueDecoder d,String unit) throws Exception {String raw=command(cmd);String hex=hexOnly(raw);String data=afterService(hex,0x41,cmd.substring(2));if(data.length()>=2){try{b.append(name).append(": ").append(d.read(data)).append(" ").append(unit).append("\n");}catch(Exception e){b.append(name).append(": raw ").append(raw).append("\n");}}else b.append(name).append(": not reported by this vehicle\n");}
    private interface ValueDecoder{double read(String h);}
    private double byteVal(String h,int i){return Integer.parseInt(h.substring(i*2,i*2+2),16);}
    private double rpm(String h){return (byteVal(h,0)*256+byteVal(h,1))/4.0;}
    private double speed(String h){return byteVal(h,0);}
    private double temp(String h){return byteVal(h,0)-40;}
    private double percent(String h){return byteVal(h,0)*100.0/255.0;}
    private double maf(String h){return (byteVal(h,0)*256+byteVal(h,1))/100.0;}
    private double trimFuel(String h){return (byteVal(h,0)-128)*100.0/128.0;}
    private String readCodes() throws Exception {
        StringBuilder b=new StringBuilder("TROUBLE CODES\n");
        appendCodes(b,"Stored codes","03","43");appendCodes(b,"Pending codes","07","47");appendCodes(b,"Permanent codes","0A","4A");
        return explain("A trouble code identifies an area the car noticed. It does not name a confirmed failed part. Save this list and have the cause checked before replacing parts.",b.toString());
    }
    private void appendCodes(StringBuilder b,String label,String mode,String response) throws Exception {
        String raw=command(mode);List<String> codes=decodeDtcResponse(raw,Integer.parseInt(response,16));
        b.append(label).append(": "); if(codes.isEmpty())b.append(raw.toUpperCase(Locale.US).contains("NO DATA")?"not supported / no reply":"none reported");else {b.append(String.join(", ",codes)).append("\n");for(String code:codes)b.append(DtcLibrary.explain(code)).append("\n");return;}b.append("\n");
    }
    private List<String> decodeDtc(String h){List<String> out=new ArrayList<>();if(h.length()%4!=0)return out;String[] prefix={"P","C","B","U"};for(int i=0;i+4<=h.length();i+=4){int x=Integer.parseInt(h.substring(i,i+2),16),y=Integer.parseInt(h.substring(i+2,i+4),16);if(x==0&&y==0)continue;int sys=(x>>6)&3;int digit=(x>>4)&3;out.add(prefix[sys]+digit+String.format(Locale.US,"%02X",((x&15)<<8)|y));}return out;}
    private List<String> decodeDtcResponse(String raw,int responseService){
        String service=String.format(Locale.US,"%02X",responseService);StringBuilder payload=new StringBuilder();boolean responseStarted=false;
        for(String line:raw.toUpperCase(Locale.US).split("\\n")){
            String h=line.replaceAll("[^0-9A-F]","");if(h.isEmpty())continue;
            if(h.startsWith(service)){responseStarted=true;payload.append(h.substring(2));}
            else if(responseStarted && line.trim().matches("(?i)[0-9a-f ]+")) payload.append(h);
        }
        String data=payload.toString();if(data.length()%4!=0)data=data.substring(0,data.length()-(data.length()%4));
        return new ArrayList<>(new java.util.LinkedHashSet<>(decodeDtc(data)));
    }
    private String readFreezeFrame() throws Exception {
        String raw=command("0202");String h=hexOnly(raw);String data=afterService(h,0x42,"02");
        StringBuilder b=new StringBuilder("FREEZE-FRAME SNAPSHOT\n");if(data.isEmpty())b.append("The vehicle did not return a freeze-frame record.\n");else b.append("Raw vehicle reply: ").append(raw).append("\n");
        return explain("Freeze frame is a small snapshot recorded when some faults were detected. It may not be available on this older car.",b.toString());
    }
    private String readReadiness() throws Exception {
        String raw=command("0101");String h=hexOnly(raw);String data=afterService(h,0x41,"01");StringBuilder b=new StringBuilder("INSPECTION READINESS\n");
        if(data.length()>=8){int a=Integer.parseInt(data.substring(0,2),16);b.append("Malfunction light: ").append((a&0x80)!=0?"ON":"OFF (as reported by the car)").append("\nStored code count reported: ").append(a&0x7f).append("\nMonitor status bytes: ").append(data.substring(4)).append("\n");b.append("Raw status: ").append(raw).append("\n");}
        else b.append("The car did not provide standard readiness data. Raw reply: ").append(raw).append("\n");
        return explain("Readiness tells whether the car has completed its own emissions checks. ‘Not ready’ can happen after a battery disconnect or code clear. This is not a mechanical inspection result.",b.toString());
    }
    private String readTestMode(String mode,String response,String heading,String plainNote) throws Exception {
        String raw=command(mode); String h=hexOnly(raw); String data=afterService(h,Integer.parseInt(response,16),null);
        StringBuilder b=new StringBuilder(heading).append("\n");
        if(data.isEmpty()) b.append("Not reported / unsupported. Raw reply: ").append(raw.isEmpty()?"(empty)":raw).append("\n");
        else b.append("Raw test data (hex): ").append(data).append("\nAdapter reply: ").append(raw).append("\n");
        return explain(plainNote,b.toString());
    }
    private String readVehicleInfo() throws Exception {
        StringBuilder b=new StringBuilder("VEHICLE INFORMATION\n");
        for(String[] request:new String[][]{{"VIN","0902"},{"Calibration ID","0904"},{"Calibration verification number","0906"}}){String raw=command(request[1]);b.append(request[0]).append(" response: ").append(raw.isEmpty()?"not reported":raw).append("\n");}
        return explain("Older vehicles may not return VIN, calibration ID, or verification numbers through standard OBD. A missing answer does not mean the car or adapter is defective.",b.toString());
    }
    private String readAllForReport() throws Exception {
        StringBuilder b=new StringBuilder("COROLLA OBD SCAN REPORT\n").append("Date: ").append(DateFormat.getDateTimeInstance().format(new Date())).append("\nAdapter: Vgate iCar Pro BT 3.0\nProtocol: ").append(protocol).append("\n\n");
        b.append(readCodes()).append("\n").append(readReadiness()).append("\n").append(readFreezeFrame()).append("\n").append(readVehicleInfo()).append("\n").append(readDashboard());return b.toString();
    }
    private void saveReport(){
        if(socket==null||!socket.isConnected()){
            if(lastReport.equals("No scan has been saved yet.")){setState("Connect and scan before saving a vehicle report.");return;}
            openReportSave(lastReport); return;
        }
        setState("Preparing full report…");reportSaved=false;lastReportIsFull=false;reportGeneration++;worker.execute(()->{try{lastReport=readAllForReport();lastReportIsFull=true;runOnUiThread(()->{results.setText(lastReport);openReportSave(lastReport);});}catch(Exception e){lastReportIsFull=false;runOnUiThread(()->setState("Report could not be read: "+e.getMessage()));}});
    }
    private void openReportSave(String report){reportBeingSaved=report;pendingReportIsFull=lastReportIsFull;pendingReportGeneration=reportGeneration;Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("text/plain");i.putExtra(Intent.EXTRA_TITLE,"Corolla_OBD_Report_"+System.currentTimeMillis()+".txt");startActivityForResult(i,901);}
    @Override protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);if(req==901&&res==RESULT_OK&&data!=null&&data.getData()!=null){try(OutputStream os=getContentResolver().openOutputStream(data.getData())){os.write(reportBeingSaved.getBytes(StandardCharsets.UTF_8));reportSaved=pendingReportIsFull&&pendingReportGeneration==reportGeneration&&socket!=null&&socket.isConnected();setState(reportSaved?"Full scan report saved. A new read or disconnect will require another full report.":"Report saved; it was not a current complete scan, so code clearing remains blocked.");}catch(Exception e){reportSaved=false;setState("Could not save report: "+e.getMessage());}}}
    private void confirmClear(){if(!reportSaved||!lastReportIsFull||socket==null||!socket.isConnected()){setState("Read and save a full report while connected before clearing codes. Any new read or disconnect invalidates that report.");return;}new AlertDialog.Builder(this).setTitle("Clear diagnostic codes?").setMessage("This sends a command that may erase stored codes and freeze-frame evidence and reset inspection readiness. Save a scan report first. Continue only if you understand this effect.").setNegativeButton("Cancel",(d,w)->{}).setPositiveButton("Clear codes",(d,w)->worker.execute(()->{try{String r=command("04");reportSaved=false;lastReportIsFull=false;reportGeneration++;String outcome=afterService(hexOnly(r),0x44,null).isEmpty()?"The car did not confirm the clear.":"The car confirmed that it accepted the clear command.";String body="CLEAR-CODE COMMAND REPLY\n"+r+"\n"+outcome+"\n";String result=explain("Code clearing can hide the evidence needed to diagnose the cause. It does not fix the car.",body);runOnUiThread(()->{if(results!=null)results.setText(result);setState(outcome);});}catch(Exception e){reportSaved=false;lastReportIsFull=false;reportGeneration++;runOnUiThread(()->setState("Clear command failed: "+e.getMessage()));}})).show();}
    private void disconnect(){worker.execute(()->{disconnectQuiet();runOnUiThread(()->{connectButton.setText("Connect");connectButton.setEnabled(true);setState("Disconnected.");});});}
    private void disconnectQuiet(){try{if(socket!=null)socket.close();}catch(Exception ignored){}socket=null;in=null;out=null;reportSaved=false;lastReportIsFull=false;reportGeneration++;}
    private void setState(String s){if(state!=null)state.setText(s);}
    private String explain(String note,String body){return body+"\nWhat this means: "+note+"\n";}
    private String trim(String s){return s.length()>90?s.substring(0,90)+"…":s;}
    private String hexOnly(String s){return s.toUpperCase(Locale.US).replaceAll("[^0-9A-F]","");}
    private String afterService(String h,int service,String pid){String prefix=String.format(Locale.US,"%02X",service)+(pid==null?"":pid);int i=h.indexOf(prefix);return i<0?"":h.substring(i+prefix.length());}
    @Override protected void onDestroy(){super.onDestroy();trendRunning=false;disconnectQuiet();worker.shutdownNow();}

    /** Lightweight offline sparkline; values are normalized independently for legibility. */
    private static final class TrendView extends View {
        private final List<Float> rpms=new ArrayList<>(), speeds=new ArrayList<>();
        private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        TrendView(Activity c){super(c);setBackgroundColor(0xffffffff);}
        synchronized void clear(){rpms.clear();speeds.clear();postInvalidate();}
        synchronized void addPoint(double rpm,double speed){rpms.add((float)rpm);speeds.add((float)speed);if(rpms.size()>40){rpms.remove(0);speeds.remove(0);}postInvalidate();}
        @Override protected synchronized void onDraw(Canvas c){super.onDraw(c);float w=getWidth(),h=getHeight();p.setColor(0xffd8e1dc);p.setStrokeWidth(2);c.drawRect(0,0,w,h,p);p.setTextSize(13);p.setColor(0xff172522);c.drawText("Recent trend   •   blue: RPM   •   green: speed",12,22,p);c.drawText("Scale is relative within each line",12,h-10,p);drawSeries(c,rpms,0xff176bba,34,h-38);drawSeries(c,speeds,0xff16855b,34,h-38);}
        private void drawSeries(Canvas c,List<Float> a,int color,float top,float bottom){if(a.size()<2)return;float max=1;for(float v:a)max=Math.max(max,v);Path path=new Path();for(int i=0;i<a.size();i++){float x=12+(getWidth()-24)*i/(float)(a.size()-1);float y=bottom-(bottom-top)*Math.min(1,a.get(i)/max);if(i==0)path.moveTo(x,y);else path.lineTo(x,y);}p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(4);c.drawPath(path,p);p.setStyle(Paint.Style.FILL);}
    }
}
