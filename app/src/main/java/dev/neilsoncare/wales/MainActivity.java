package dev.neilsoncare.wales;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.Bundle;
import android.text.InputType;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * Neilson Care Wales v1.0.0
 * Wales childminder compliance records. Offline-first: no INTERNET permission,
 * all records stay in app-private storage on the childminder's device.
 * Aligned to: Child Minding and Day Care (Wales) Regulations 2010 Reg 30/Schedule 3,
 * National Minimum Standards for Regulated Childcare (Wales) Standards 5, 6, 18, 20,
 * UK GDPR / Data Protection Act 2018 principles. This app supports compliance;
 * it does not guarantee CIW compliance and is not legal advice.
 */
public class MainActivity extends Activity {
    SharedPreferences prefs;
    JSONArray children, register, diary, incidents, audit;
    JSONObject setting, policies;
    LinearLayout root, content;
    String tab = "Home";
    boolean welsh = false;
    static final int TEAL = Color.rgb(0,105,110), DARK = Color.rgb(18,38,48), BG = Color.rgb(244,247,247), RED = Color.rgb(176,32,40), AMBER = Color.rgb(176,106,0), GREEN = Color.rgb(22,120,60);
    SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.UK);
    SimpleDateFormat dayf = new SimpleDateFormat("yyyy-MM-dd", Locale.UK);

    String t(String en, String cy){ return welsh ? cy : en; }

    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        prefs = getSharedPreferences("neilson_care_wales", MODE_PRIVATE);
        load();
        if(prefs.getString("pinHash","").isEmpty()) showSetPin(); else showPin();
    }
    void load(){
        try{
            children = new JSONArray(prefs.getString("children","[]"));
            register = new JSONArray(prefs.getString("register","[]"));
            diary = new JSONArray(prefs.getString("diary","[]"));
            incidents = new JSONArray(prefs.getString("incidents","[]"));
            audit = new JSONArray(prefs.getString("audit","[]"));
            setting = new JSONObject(prefs.getString("setting","{}"));
            policies = new JSONObject(prefs.getString("policies","{}"));
            welsh = prefs.getBoolean("welsh", false);
        }catch(Exception e){ children=new JSONArray(); register=new JSONArray(); diary=new JSONArray(); incidents=new JSONArray(); audit=new JSONArray(); setting=new JSONObject(); policies=new JSONObject(); }
    }
    void save(){
        prefs.edit().putString("children",children.toString()).putString("register",register.toString())
            .putString("diary",diary.toString()).putString("incidents",incidents.toString())
            .putString("audit",audit.toString()).putString("setting",setting.toString())
            .putString("policies",policies.toString()).putBoolean("welsh",welsh).apply();
    }
    void log(String action){ try{ JSONObject o=new JSONObject(); o.put("at",df.format(new Date())); o.put("action",action); audit.put(o); }catch(Exception ignored){} save(); }
    String hash(String s){ try{ MessageDigest m=MessageDigest.getInstance("SHA-256"); byte[] d=m.digest(("ncw:"+s).getBytes("UTF-8")); StringBuilder sb=new StringBuilder(); for(byte x:d) sb.append(String.format("%02x",x)); return sb.toString(); }catch(Exception e){ return s; } }

    // ---------- UI helpers ----------
    TextView tv(String s,int size,int color,boolean bold){ TextView v=new TextView(this); v.setText(s); v.setTextSize(size); v.setTextColor(color); if(bold) v.setTypeface(Typeface.DEFAULT_BOLD); v.setPadding(0,6,0,6); return v; }
    Button btn(String s, View.OnClickListener l){ Button b=new Button(this); b.setText(s); b.setAllCaps(false); b.setTextColor(Color.WHITE); b.setBackgroundColor(TEAL); b.setPadding(18,12,18,12); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.setMargins(0,8,0,8); b.setLayoutParams(p); b.setOnClickListener(l); return b; }
    Button btn2(String s, View.OnClickListener l){ Button b=btn(s,l); b.setBackgroundColor(DARK); return b; }
    EditText field(String hint,String val){ EditText e=new EditText(this); e.setHint(hint); e.setText(val==null?"":val); e.setSingleLine(false); e.setPadding(16,14,16,14); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.setMargins(0,6,0,6); e.setLayoutParams(p); return e; }
    CheckBox check(String s,boolean v){ CheckBox c=new CheckBox(this); c.setText(s); c.setChecked(v); c.setTextSize(16); c.setPadding(0,8,0,8); return c; }
    LinearLayout card(){ LinearLayout c=new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setBackgroundColor(Color.WHITE); c.setPadding(24,18,24,18); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.setMargins(0,10,0,10); c.setLayoutParams(p); return c; }
    void toast(String s){ Toast.makeText(this,s,Toast.LENGTH_LONG).show(); }

    void shell(){
        root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(BG);
        LinearLayout head=new LinearLayout(this); head.setOrientation(LinearLayout.VERTICAL); head.setBackgroundColor(DARK); head.setPadding(28,26,28,18);
        head.addView(tv("Neilson Care Wales",24,Color.WHITE,true));
        head.addView(tv(t("Childminder compliance records — Wales (CIW)","Cofnodion cydymffurfio gwarchodwyr plant — Cymru (AGC)"),14,Color.rgb(190,220,220),false));
        root.addView(head);
        HorizontalScrollView hs=new HorizontalScrollView(this);
        LinearLayout tabs=new LinearLayout(this); tabs.setOrientation(LinearLayout.HORIZONTAL); tabs.setPadding(10,10,10,10);
        String[][] names={{"Home",t("Home","Hafan")},{"Register",t("Register","Cofrestr")},{"Children",t("Children","Plant")},{"Diary",t("Diary","Dyddiadur")},{"Incidents",t("Incidents","Digwyddiadau")},{"Compliance",t("Compliance","Cydymffurfio")},{"Export",t("CIW Export","Allforio AGC")}};
        for(String[] n:names){ Button b=new Button(this); b.setText(n[1]); b.setAllCaps(false); b.setTextColor(tab.equals(n[0])?Color.WHITE:DARK); b.setBackgroundColor(tab.equals(n[0])?TEAL:Color.rgb(220,232,232)); final String key=n[0]; b.setOnClickListener(v->{tab=key; shell();}); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,-2); p.setMargins(5,0,5,0); b.setLayoutParams(p); tabs.addView(b); }
        hs.addView(tabs); root.addView(hs);
        ScrollView sv=new ScrollView(this); content=new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL); content.setPadding(24,12,24,40); sv.addView(content);
        root.addView(sv,new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root);
        if(tab.equals("Home")) home(); else if(tab.equals("Register")) registerTab(); else if(tab.equals("Children")) childrenTab();
        else if(tab.equals("Diary")) diaryTab(); else if(tab.equals("Incidents")) incidentsTab(); else if(tab.equals("Compliance")) complianceTab(); else exportTab();
    }

    void showSetPin(){
        LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); l.setPadding(36,60,36,36); l.setBackgroundColor(BG);
        l.addView(tv("Neilson Care Wales",26,DARK,true));
        l.addView(tv("Set a 4–8 digit PIN. Records stay on this device only — this app has no internet access in v1. Keep the device locked and backed up securely; records must be available for CIW inspection and kept at least 3 years after a child last attends.",16,DARK,false));
        EditText pin=field("New PIN",""); pin.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_VARIATION_PASSWORD); l.addView(pin);
        EditText pin2=field("Confirm PIN",""); pin2.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_VARIATION_PASSWORD); l.addView(pin2);
        l.addView(btn("Set PIN and start",v->{ String a=pin.getText().toString().trim(); if(a.length()<4||a.length()>8){toast("PIN must be 4–8 digits");return;} if(!a.equals(pin2.getText().toString().trim())){toast("PINs do not match");return;} prefs.edit().putString("pinHash",hash(a)).apply(); log("PIN set"); shell(); }));
        setContentView(l);
    }
    void showPin(){
        LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); l.setPadding(36,60,36,36); l.setBackgroundColor(BG);
        l.addView(tv("Neilson Care Wales",26,DARK,true));
        l.addView(tv("Enter PIN to open child records.",16,DARK,false));
        EditText pin=field("PIN",""); pin.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_VARIATION_PASSWORD); l.addView(pin);
        l.addView(btn("Unlock",v->{ if(hash(pin.getText().toString().trim()).equals(prefs.getString("pinHash",""))){ log("Unlocked"); shell(); } else toast("Wrong PIN"); }));
        setContentView(l);
    }

    // ---------- Home ----------
    int presentCount(){ int n=0; String today=dayf.format(new Date()); for(int i=0;i<register.length();i++){ JSONObject r=register.optJSONObject(i); if(r!=null && r.optString("date").equals(today) && r.optString("out").isEmpty()) n++; } return n; }
    void home(){
        LinearLayout c=card();
        c.addView(tv(t("Today","Heddiw")+" — "+dayf.format(new Date()),20,DARK,true));
        c.addView(tv(t("Children present now: ","Plant yn bresennol nawr: ")+presentCount()+"   •   "+t("Children on roll: ","Plant ar y gofrestr: ")+children.length(),17,DARK,false));
        int missing=0; for(int i=0;i<children.length();i++){ JSONObject k=children.optJSONObject(i); if(k!=null && (k.optString("parentPhone").isEmpty()||k.optString("gp").isEmpty()||k.optString("dob").isEmpty())) missing++; }
        c.addView(tv(missing==0?t("✓ Core child records look complete.","✓ Mae cofnodion craidd y plant yn gyflawn."):t("⚠ "+missing+" child record(s) missing DOB, parent phone or GP — CIW Schedule 3 requires these.","⚠ Cofnodion yn anghyflawn."),16,missing==0?GREEN:RED,true));
        String[] pol={"Safeguarding / child protection","Mobile phone, camera & photo policy","AI use policy (no identifiable child photos in AI tools)","Data protection & confidentiality (UK GDPR)","Fire safety & evacuation","Complaints procedure","Lost / not-collected child procedure","Medication procedure","Welsh language Active Offer","SASS submitted (annual)","Quality of Care Review (annual)"};
        int done=0; for(String p:pol) if(policies.optBoolean(p)) done++;
        c.addView(tv(t("Policies & annual duties: ","Polisïau: ")+done+"/"+pol.length,16,done==pol.length?GREEN:AMBER,true));
        content.addView(c);
        LinearLayout s=card(); s.addView(tv(t("Setting details","Manylion y lleoliad"),19,DARK,true));
        EditText name=field("Childminder / registered person name",setting.optString("name")); s.addView(name);
        EditText addr=field("Setting address",setting.optString("address")); s.addView(addr);
        EditText phone=field("Setting phone",setting.optString("phone")); s.addView(phone);
        EditText ciw=field("CIW registration number",setting.optString("ciw")); s.addView(ciw);
        s.addView(btn(t("Save setting","Cadw"),v->{ try{ setting.put("name",name.getText().toString().trim()); setting.put("address",addr.getText().toString().trim()); setting.put("phone",phone.getText().toString().trim()); setting.put("ciw",ciw.getText().toString().trim()); }catch(Exception ignored){} log("Setting details saved"); toast("Saved"); shell(); }));
        content.addView(s);
        content.addView(btn2(welsh?"Switch to English":"Newid i Gymraeg (main headings)",v->{ welsh=!welsh; save(); shell(); }));
        content.addView(btn2(t("Lock app","Cloi"),v->showPin()));
        LinearLayout legal=card(); legal.addView(tv("Legal basis & limits",17,DARK,true));
        legal.addView(tv("Built for Wales: Child Minding and Day Care (Wales) Regulations 2010 (Regulation 30 & Schedule 3 records), National Minimum Standards for Regulated Childcare — Standard 5 Records, Standard 6 Working with parents, Standard 18 Quality of Care, Standard 20 Safeguarding. Records must be secure, confidential, shared with parents (unless welfare risk), retained ≥3 years after last attendance, and available to CIW on request.\n\nThe December 2026 DfE phones/photos/AI guidance is England-only and non-statutory; this app adopts its good practice (consent-specific photos, no identifiable child images in AI tools) without claiming it is Welsh law.\n\nThis app supports compliance. It does not guarantee a CIW rating and is not legal advice. You remain the data controller: complete a DPIA, register with the ICO if required, and keep paper backup for inspection if the device fails.",14,DARK,false));
        content.addView(legal);
    }

    // ---------- Children ----------
    JSONObject childById(String id){ for(int i=0;i<children.length();i++){ JSONObject k=children.optJSONObject(i); if(k!=null&&k.optString("id").equals(id)) return k; } return null; }
    String[] childNames(){ String[] n=new String[children.length()]; for(int i=0;i<children.length();i++) n[i]=children.optJSONObject(i).optString("name","(unnamed)"); return n; }
    Spinner childSpinner(){ Spinner sp=new Spinner(this); sp.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,childNames())); return sp; }
    JSONObject selectedChild(Spinner sp){ int i=sp.getSelectedItemPosition(); return (i>=0&&i<children.length())?children.optJSONObject(i):null; }

    void childrenTab(){
        content.addView(btn(t("+ Add child"," + Ychwanegu plentyn"),v->editChild(null)));
        if(children.length()==0){ content.addView(tv("No children yet. Add each child with parent, GP, allergy/dietary/health details and consents — these are Schedule 3 records.",16,DARK,false)); }
        for(int i=0;i<children.length();i++){ JSONObject k=children.optJSONObject(i); if(k==null) continue;
            LinearLayout c=card();
            c.addView(tv(k.optString("name"),19,DARK,true));
            c.addView(tv("DOB: "+k.optString("dob")+"  •  Sex: "+k.optString("sex")+"\nParent: "+k.optString("parentName")+"  "+k.optString("parentPhone")+"\nAllergies: "+k.optString("allergies")+"  •  Dietary: "+k.optString("dietary")+"\nHealth: "+k.optString("health")+"\nAuthorised collectors: "+k.optString("collectors")+"\nConsents — parent-feed photos: "+yn(k.optBoolean("consentPhoto"))+", display: "+yn(k.optBoolean("consentDisplay"))+", social media: "+yn(k.optBoolean("consentSocial"))+", outings: "+yn(k.optBoolean("consentOutings"))+", emergency medical: "+yn(k.optBoolean("consentMedical")),15,DARK,false));
            final JSONObject kk=k;
            c.addView(btn("Edit / consents",v->editChild(kk)));
            c.addView(btn2("Parent daily summary (share)",v->shareText("Daily summary — "+kk.optString("name"),parentSummary(kk))));
            content.addView(c);
        }
    }
    String yn(boolean b){ return b?"YES":"NO"; }
    void editChild(JSONObject existing){
        ScrollView sv=new ScrollView(this); LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); l.setPadding(28,24,28,40); l.setBackgroundColor(BG); sv.addView(l);
        l.addView(tv(existing==null?"Add child":"Edit child",22,DARK,true));
        JSONObject k=existing==null?new JSONObject():existing;
        EditText name=field("Child full name *",k.optString("name")); l.addView(name);
        EditText dob=field("Date of birth (YYYY-MM-DD) *",k.optString("dob")); l.addView(dob);
        EditText sex=field("Sex",k.optString("sex")); l.addView(sex);
        EditText addr=field("Child home address",k.optString("address")); l.addView(addr);
        EditText parent=field("Parent/carer name *",k.optString("parentName")); l.addView(parent);
        EditText paddr=field("Parent address",k.optString("parentAddress")); l.addView(paddr);
        EditText phone=field("Parent phone *",k.optString("parentPhone")); phone.setInputType(InputType.TYPE_CLASS_PHONE); l.addView(phone);
        EditText gp=field("Registered GP name/address *",k.optString("gp")); l.addView(gp);
        EditText allergies=field("Allergies (write None if none)",k.optString("allergies")); l.addView(allergies);
        EditText dietary=field("Dietary needs",k.optString("dietary")); l.addView(dietary);
        EditText health=field("Health needs / medication",k.optString("health")); l.addView(health);
        EditText collectors=field("Authorised collectors (named by parent)",k.optString("collectors")); l.addView(collectors);
        l.addView(tv("Written parental consents (specific, withdrawable at any time)",17,DARK,true));
        CheckBox cPhoto=check("Photos/videos shared to this child's parent feed only",k.optBoolean("consentPhoto")); l.addView(cPhoto);
        CheckBox cDisplay=check("Photos on setting display",k.optBoolean("consentDisplay")); l.addView(cDisplay);
        CheckBox cSocial=check("Photos on social media / website",k.optBoolean("consentSocial")); l.addView(cSocial);
        CheckBox cOut=check("Outings / trips",k.optBoolean("consentOutings")); l.addView(cOut);
        CheckBox cMed=check("Emergency medical treatment",k.optBoolean("consentMedical")); l.addView(cMed);
        l.addView(tv("Rule: never share a group photo unless every identifiable child in it has consent for that use. Never upload identifiable child photos to AI tools.",14,RED,true));
        l.addView(btn("Save child",v->{
            if(name.getText().toString().trim().isEmpty()||dob.getText().toString().trim().isEmpty()||parent.getText().toString().trim().isEmpty()||phone.getText().toString().trim().isEmpty()){ toast("Name, DOB, parent name and phone are required"); return; }
            try{
                if(existing==null){ k.put("id",UUID.randomUUID().toString()); children.put(k); }
                k.put("name",name.getText().toString().trim()); k.put("dob",dob.getText().toString().trim()); k.put("sex",sex.getText().toString().trim());
                k.put("address",addr.getText().toString().trim()); k.put("parentName",parent.getText().toString().trim()); k.put("parentAddress",paddr.getText().toString().trim());
                k.put("parentPhone",phone.getText().toString().trim()); k.put("gp",gp.getText().toString().trim()); k.put("allergies",allergies.getText().toString().trim());
                k.put("dietary",dietary.getText().toString().trim()); k.put("health",health.getText().toString().trim()); k.put("collectors",collectors.getText().toString().trim());
                k.put("consentPhoto",cPhoto.isChecked()); k.put("consentDisplay",cDisplay.isChecked()); k.put("consentSocial",cSocial.isChecked());
                k.put("consentOutings",cOut.isChecked()); k.put("consentMedical",cMed.isChecked());
                k.put("consentsRecordedAt",df.format(new Date()));
            }catch(Exception ignored){}
            log("Child record saved: "+name.getText().toString().trim()); tab="Children"; shell();
        }));
        l.addView(btn2("Cancel",v->{tab="Children"; shell();}));
        if(existing!=null) l.addView(btn2("Delete child record",v->confirm("Delete this child record? Retention rules may require keeping records 3 years after last attendance.",()->{
            JSONArray n=new JSONArray(); for(int i=0;i<children.length();i++){ JSONObject x=children.optJSONObject(i); if(x!=null&&!x.optString("id").equals(k.optString("id"))) n.put(x); } children=n; log("Child record deleted"); tab="Children"; shell();
        })));
        setContentView(sv);
    }
    void confirm(String msg,Runnable yes){ new AlertDialog.Builder(this).setMessage(msg).setPositiveButton("Yes",(d,w)->yes.run()).setNegativeButton("No",null).show(); }
    String parentSummary(JSONObject k){
        StringBuilder sb=new StringBuilder(); String today=dayf.format(new Date());
        sb.append("Daily summary for ").append(k.optString("name")).append(" — ").append(today).append("\n");
        sb.append("Setting: ").append(setting.optString("name")).append("\n\n");
        boolean any=false;
        for(int i=0;i<diary.length();i++){ JSONObject d=diary.optJSONObject(i); if(d!=null&&d.optString("childId").equals(k.optString("id"))&&d.optString("at").startsWith(today)){ sb.append(d.optString("at").substring(11)).append("  ").append(d.optString("type")).append(": ").append(d.optString("note")).append("\n"); any=true; } }
        if(!any) sb.append("No diary entries recorded today yet.\n");
        sb.append("\nPhotos are shared only where written consent is recorded. Reply to the childminder directly with any questions.");
        return sb.toString();
    }
    void shareText(String title,String text){ Intent i=new Intent(Intent.ACTION_SEND); i.setType("text/plain"); i.putExtra(Intent.EXTRA_SUBJECT,title); i.putExtra(Intent.EXTRA_TEXT,text); startActivity(Intent.createChooser(i,title)); log("Shared: "+title); }

    // ---------- Register ----------
    void registerTab(){
        if(children.length()==0){ content.addView(tv("Add a child first (Children tab).",16,DARK,false)); return; }
        LinearLayout c=card(); c.addView(tv(t("Sign in / out","Mewngofnodi / allan"),19,DARK,true));
        Spinner sp=childSpinner(); c.addView(sp);
        EditText adult=field("Adult dropping off / collecting (must be parent or authorised collector)",""); c.addView(adult);
        EditText carer=field("Person looking after child (childminder/assistant)",setting.optString("name")); c.addView(carer);
        c.addView(btn("Sign IN now",v->{ JSONObject k=selectedChild(sp); if(k==null)return; try{ JSONObject r=new JSONObject(); r.put("id",UUID.randomUUID().toString()); r.put("childId",k.optString("id")); r.put("childName",k.optString("name")); r.put("date",dayf.format(new Date())); r.put("in",df.format(new Date())); r.put("out",""); r.put("adultIn",adult.getText().toString().trim()); r.put("adultOut",""); r.put("carer",carer.getText().toString().trim()); register.put(r);}catch(Exception ignored){} log("Sign in: "+k.optString("name")); shell(); }));
        c.addView(btn2("Sign OUT now",v->{ JSONObject k=selectedChild(sp); if(k==null)return; String who=adult.getText().toString().trim();
            if(who.isEmpty()){ toast("Enter who is collecting — under-8s only to parent-named individuals"); return; }
            String auth=(k.optString("parentName")+" "+k.optString("collectors")).toLowerCase(Locale.UK);
            if(!auth.contains(who.toLowerCase(Locale.UK).split(" ")[0])){ confirm("WARNING: '"+who+"' is not clearly on the authorised list ("+k.optString("parentName")+"; "+k.optString("collectors")+"). Only release if you have verified identity and parental agreement. Record anyway?",()->doSignOut(k,who)); return; }
            doSignOut(k,who);
        }));
        content.addView(c);
        content.addView(tv(t("Today's register","Cofrestr heddiw"),19,DARK,true));
        String today=dayf.format(new Date()); boolean any=false;
        for(int i=register.length()-1;i>=0;i--){ JSONObject r=register.optJSONObject(i); if(r==null||!r.optString("date").equals(today)) continue; any=true;
            LinearLayout x=card(); x.addView(tv(r.optString("childName")+(r.optString("out").isEmpty()?"  ● PRESENT":"  ○ left"),17,r.optString("out").isEmpty()?GREEN:DARK,true));
            x.addView(tv("In: "+r.optString("in")+" by "+r.optString("adultIn")+"\nOut: "+(r.optString("out").isEmpty()?"—":r.optString("out")+" to "+r.optString("adultOut"))+"\nLooked after by: "+r.optString("carer"),15,DARK,false)); content.addView(x);
        }
        if(!any) content.addView(tv("No attendance recorded today.",15,DARK,false));
        content.addView(tv("Ratios: check your CIW registration conditions and the June 2026 National Minimum Standards for your exact age ratios and assistant rules before accepting extra children. This app counts attendance; it does not certify ratios.",14,AMBER,true));
    }
    void doSignOut(JSONObject k,String who){ String today=dayf.format(new Date());
        for(int i=register.length()-1;i>=0;i--){ JSONObject r=register.optJSONObject(i); if(r!=null&&r.optString("childId").equals(k.optString("id"))&&r.optString("date").equals(today)&&r.optString("out").isEmpty()){ try{ r.put("out",df.format(new Date())); r.put("adultOut",who);}catch(Exception ignored){} log("Sign out: "+k.optString("name")+" to "+who); shell(); return; } }
        toast("No open sign-in today for this child");
    }

    // ---------- Diary ----------
    void diaryTab(){
        if(children.length()==0){ content.addView(tv("Add a child first (Children tab).",16,DARK,false)); return; }
        LinearLayout c=card(); c.addView(tv(t("Daily diary","Dyddiadur dyddiol"),19,DARK,true));
        Spinner sp=childSpinner(); c.addView(sp);
        Spinner type=new Spinner(this); type.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Meal / snack","Drink","Sleep","Nappy / toilet","Activity / learning","Mood / wellbeing","Photo taken (consent checked)","Note for parent"})); c.addView(type);
        EditText note=field("What happened? (times, amounts, achievement, next steps)",""); c.addView(note);
        c.addView(btn("Add diary entry",v->{ JSONObject k=selectedChild(sp); if(k==null)return; String ty=String.valueOf(type.getSelectedItem());
            if(ty.startsWith("Photo")&&!k.optBoolean("consentPhoto")){ toast("BLOCKED: no parent-feed photo consent recorded for this child"); return; }
            try{ JSONObject d=new JSONObject(); d.put("childId",k.optString("id")); d.put("childName",k.optString("name")); d.put("type",ty); d.put("note",note.getText().toString().trim()); d.put("at",df.format(new Date())); diary.put(d);}catch(Exception ignored){}
            log("Diary: "+k.optString("name")+" "+ty); shell();
        }));
        content.addView(c);
        String today=dayf.format(new Date());
        for(int i=diary.length()-1;i>=0;i--){ JSONObject d=diary.optJSONObject(i); if(d==null||!d.optString("at").startsWith(today)) continue;
            LinearLayout x=card(); x.addView(tv(d.optString("childName")+" — "+d.optString("type"),16,DARK,true)); x.addView(tv(d.optString("at")+"\n"+d.optString("note"),15,DARK,false)); content.addView(x);
        }
    }

    // ---------- Incidents ----------
    void incidentsTab(){
        if(children.length()==0){ content.addView(tv("Add a child first (Children tab).",16,DARK,false)); return; }
        LinearLayout c=card(); c.addView(tv("Accidents, medication, safeguarding & complaints",19,DARK,true));
        Spinner sp=childSpinner(); c.addView(sp);
        Spinner type=new Spinner(this); type.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Accident / injury","Illness","Medication given","Safeguarding concern","Complaint","Significant event"})); c.addView(type);
        EditText what=field("What happened? Facts only, times, witnesses, action taken",""); c.addView(what);
        CheckBox notified=check("Parent/carer notified (record time in notes)",false); c.addView(notified);
        CheckBox referred=check("Referred / reported (CIW, safeguarding, GP, police as applicable)",false); c.addView(referred);
        c.addView(tv("Safeguarding: follow Wales Safeguarding Procedures and your policy immediately. Do not delay referral to complete app records. In an emergency call 999.",14,RED,true));
        c.addView(btn("Record incident",v->{ JSONObject k=selectedChild(sp); if(k==null)return; if(what.getText().toString().trim().isEmpty()){toast("Describe what happened");return;}
            try{ JSONObject d=new JSONObject(); d.put("childId",k.optString("id")); d.put("childName",k.optString("name")); d.put("type",String.valueOf(type.getSelectedItem())); d.put("note",what.getText().toString().trim()); d.put("parentNotified",notified.isChecked()); d.put("referred",referred.isChecked()); d.put("at",df.format(new Date())); incidents.put(d);}catch(Exception ignored){}
            log("Incident: "+k.optString("name")+" "+type.getSelectedItem()); shell();
        }));
        content.addView(c);
        for(int i=incidents.length()-1;i>=0;i--){ JSONObject d=incidents.optJSONObject(i); if(d==null) continue;
            LinearLayout x=card(); x.addView(tv(d.optString("childName")+" — "+d.optString("type"),16,DARK,true));
            x.addView(tv(d.optString("at")+"\n"+d.optString("note")+"\nParent notified: "+yn(d.optBoolean("parentNotified"))+"  •  Referred/reported: "+yn(d.optBoolean("referred")),15,DARK,false)); content.addView(x);
        }
    }

    // ---------- Compliance ----------
    void complianceTab(){
        String[][] items={
            {"Safeguarding / child protection","Policy, designated lead, Wales Safeguarding Procedures, allegations procedure (NMS 20)."},
            {"Mobile phone, camera & photo policy","Personal phones secured during care; setting device only for child photos; specific written consent; secure storage; deletion when no longer needed."},
            {"AI use policy (no identifiable child photos in AI tools)","Never upload identifiable child photos/details to public or unapproved AI tools; check AI-planned activities for risk."},
            {"Data protection & confidentiality (UK GDPR)","Privacy notice for parents, lawful basis, retention ≥3 years, secure storage, subject-access process, ICO registration if required, DPIA."},
            {"Fire safety & evacuation","Risk assessment, drills recorded, escape routes, smoke/CO alarms tested."},
            {"Complaints procedure","Available to parents, recorded, outcomes shared; CIW contact details provided."},
            {"Lost / not-collected child procedure","Named collectors only for under-8s; late-collection and lost-child steps rehearsed."},
            {"Medication procedure","Written parental consent, storage, administration record, liquid paracetamol rules per NMS annex."},
            {"Welsh language Active Offer","Welsh-language service offered proactively; bilingual policies/signage where possible."},
            {"SASS submitted (annual)","Self Assessment of Service Statement via CIW Online each year."},
            {"Quality of Care Review (annual)","Review quality, write report within 28 days, at least annually (NMS 18)."}
        };
        content.addView(tv(t("Compliance checklist","Rhestr cydymffurfio"),20,DARK,true));
        content.addView(tv("Tick only when the policy/action is genuinely in place and evidenced. Ticking a box does not make you compliant.",14,AMBER,true));
        for(String[] it:items){ LinearLayout c=card(); CheckBox cb=check(it[0],policies.optBoolean(it[0])); final String key=it[0];
            cb.setOnCheckedChangeListener((v,checked)->{ try{ policies.put(key,checked); policies.put(key+"|date",checked?dayf.format(new Date()):""); }catch(Exception ignored){} log("Compliance "+(checked?"done: ":"undone: ")+key); });
            c.addView(cb); c.addView(tv(it[1]+"\nLast marked: "+policies.optString(key+"|date","—"),14,DARK,false)); content.addView(c); }
    }

    // ---------- Export ----------
    String ciwReport(){
        StringBuilder sb=new StringBuilder();
        sb.append("NEILSON CARE WALES — CIW INSPECTION RECORDS EXPORT\nGenerated: ").append(df.format(new Date())).append("\n");
        sb.append("Setting: ").append(setting.optString("name")).append("\nAddress: ").append(setting.optString("address")).append("\nPhone: ").append(setting.optString("phone")).append("\nCIW reg: ").append(setting.optString("ciw")).append("\n\n");
        sb.append("CHILDREN ON ROLL (").append(children.length()).append(")\n");
        for(int i=0;i<children.length();i++){ JSONObject k=children.optJSONObject(i); if(k==null)continue;
            sb.append("- ").append(k.optString("name")).append(" | DOB ").append(k.optString("dob")).append(" | Sex ").append(k.optString("sex"))
              .append("\n  Address: ").append(k.optString("address")).append("\n  Parent: ").append(k.optString("parentName")).append(", ").append(k.optString("parentAddress")).append(", ").append(k.optString("parentPhone"))
              .append("\n  GP: ").append(k.optString("gp")).append("\n  Allergies: ").append(k.optString("allergies")).append(" | Dietary: ").append(k.optString("dietary")).append(" | Health: ").append(k.optString("health"))
              .append("\n  Authorised collectors: ").append(k.optString("collectors"))
              .append("\n  Consents: photo-feed ").append(yn(k.optBoolean("consentPhoto"))).append(", display ").append(yn(k.optBoolean("consentDisplay"))).append(", social ").append(yn(k.optBoolean("consentSocial"))).append(", outings ").append(yn(k.optBoolean("consentOutings"))).append(", medical ").append(yn(k.optBoolean("consentMedical"))).append(" (recorded ").append(k.optString("consentsRecordedAt")).append(")\n");
        }
        sb.append("\nATTENDANCE REGISTER\n");
        for(int i=0;i<register.length();i++){ JSONObject r=register.optJSONObject(i); if(r==null)continue; sb.append("- ").append(r.optString("date")).append(" ").append(r.optString("childName")).append(" in ").append(r.optString("in")).append(" by ").append(r.optString("adultIn")).append("; out ").append(r.optString("out").isEmpty()?"(present)":r.optString("out")+" to "+r.optString("adultOut")).append("; carer ").append(r.optString("carer")).append("\n"); }
        sb.append("\nDIARY\n");
        for(int i=0;i<diary.length();i++){ JSONObject d=diary.optJSONObject(i); if(d==null)continue; sb.append("- ").append(d.optString("at")).append(" ").append(d.optString("childName")).append(" ").append(d.optString("type")).append(": ").append(d.optString("note")).append("\n"); }
        sb.append("\nACCIDENTS / MEDICATION / SAFEGUARDING / COMPLAINTS\n");
        for(int i=0;i<incidents.length();i++){ JSONObject d=incidents.optJSONObject(i); if(d==null)continue; sb.append("- ").append(d.optString("at")).append(" ").append(d.optString("childName")).append(" ").append(d.optString("type")).append(": ").append(d.optString("note")).append(" | Parent notified ").append(yn(d.optBoolean("parentNotified"))).append(" | Referred ").append(yn(d.optBoolean("referred"))).append("\n"); }
        sb.append("\nPOLICIES & ANNUAL DUTIES\n");
        Iterator<String> keys=policies.keys(); while(keys.hasNext()){ String key=keys.next(); if(key.contains("|")) continue; sb.append("- ").append(key).append(": ").append(policies.optBoolean(key)?"in place ("+policies.optString(key+"|date")+")":"NOT marked").append("\n"); }
        sb.append("\nAUDIT LOG\n");
        for(int i=0;i<audit.length();i++){ JSONObject a=audit.optJSONObject(i); if(a==null)continue; sb.append("- ").append(a.optString("at")).append(" ").append(a.optString("action")).append("\n"); }
        sb.append("\nRetention: keep individual child records at least 3 years after last attendance. Share records with parents except where welfare would be at risk. This export contains personal data — handle under UK GDPR.");
        return sb.toString();
    }
    void exportTab(){
        content.addView(tv(t("CIW inspection export","Allforio arolygu AGC"),20,DARK,true));
        content.addView(tv("Produces the Schedule 3 / Standard 5 records held in this app: children, parents, GP, allergies/dietary/health, attendance with carers and collectors, diary, incidents, consents, policies and audit log.\n\nShare only with CIW, the child's parent (their child only), or another lawful recipient. This export contains personal data.",15,DARK,false));
        content.addView(btn("Share / print CIW export",v->shareText("CIW records export — "+setting.optString("name"),ciwReport())));
        LinearLayout c=card(); c.addView(tv("Preview",17,DARK,true)); TextView pre=tv(ciwReport(),12,DARK,false); pre.setTypeface(Typeface.MONOSPACE); c.addView(pre); content.addView(c);
        content.addView(btn2("Add demo child (for testing only)",v->{ try{ JSONObject k=new JSONObject(); k.put("id",UUID.randomUUID().toString()); k.put("name","Demo Child"); k.put("dob","2023-05-01"); k.put("sex","Female"); k.put("address","1 Demo Street, Barry"); k.put("parentName","Demo Parent"); k.put("parentAddress","1 Demo Street, Barry"); k.put("parentPhone","07000000000"); k.put("gp","Demo GP Surgery, Barry"); k.put("allergies","None"); k.put("dietary","None"); k.put("health","None"); k.put("collectors","Demo Grandparent"); k.put("consentPhoto",true); k.put("consentDisplay",false); k.put("consentSocial",false); k.put("consentOutings",true); k.put("consentMedical",true); k.put("consentsRecordedAt",df.format(new Date())); children.put(k);}catch(Exception ignored){} log("Demo child added"); shell(); }));
        content.addView(btn2("Erase ALL records on this device",v->confirm("Erase ALL children, register, diary, incidents and audit records? This cannot be undone and may breach retention duties.",()->{ children=new JSONArray(); register=new JSONArray(); diary=new JSONArray(); incidents=new JSONArray(); audit=new JSONArray(); policies=new JSONObject(); save(); toast("All records erased"); shell(); })));
    }
}
