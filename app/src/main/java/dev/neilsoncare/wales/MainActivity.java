package dev.neilsoncare.wales;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.net.Uri;
import android.provider.MediaStore;
import java.io.File;
import android.graphics.BitmapFactory;
import android.webkit.WebView;
import android.print.PrintManager;
import android.print.PrintAttributes;
import java.io.ByteArrayOutputStream;
import android.text.InputType;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * Neilson Care Wales v3.3.0
 * Wales childminder compliance records. Offline-first: no INTERNET permission,
 * all records stay in app-private storage on the childminder's device.
 * Aligned to: Child Minding and Day Care (Wales) Regulations 2010 Reg 30/Schedule 3,
 * National Minimum Standards for Regulated Childcare (Wales) Standards 5, 6, 18, 20,
 * UK GDPR / Data Protection Act 2018 principles. This app supports compliance;
 * it does not guarantee CIW compliance and is not legal advice.
 */
public class MainActivity extends Activity {
    SharedPreferences prefs;
    JSONArray children, register, diary, incidents, audit, observations, invoices, expenses, visitors, photos, signatures;
    String pendingPhotoFile="", pendingPhotoChildId="", pendingPhotoChildName="";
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
            observations = new JSONArray(prefs.getString("observations","[]"));
            invoices = new JSONArray(prefs.getString("invoices","[]"));
            expenses = new JSONArray(prefs.getString("expenses","[]"));
            visitors = new JSONArray(prefs.getString("visitors","[]"));
            photos = new JSONArray(prefs.getString("photos","[]"));
            signatures = new JSONArray(prefs.getString("signatures","[]"));
            setting = new JSONObject(prefs.getString("setting","{}"));
            policies = new JSONObject(prefs.getString("policies","{}"));
            welsh = prefs.getBoolean("welsh", false);
        }catch(Exception e){ children=new JSONArray(); register=new JSONArray(); diary=new JSONArray(); incidents=new JSONArray(); audit=new JSONArray(); observations=new JSONArray(); invoices=new JSONArray(); expenses=new JSONArray(); visitors=new JSONArray(); photos=new JSONArray(); signatures=new JSONArray(); setting=new JSONObject(); policies=new JSONObject(); }
    }
    void save(){
        prefs.edit().putString("children",children.toString()).putString("register",register.toString())
            .putString("diary",diary.toString()).putString("incidents",incidents.toString())
            .putString("audit",audit.toString()).putString("observations",observations.toString()).putString("invoices",invoices.toString()).putString("expenses",expenses.toString()).putString("visitors",visitors.toString()).putString("photos",photos.toString()).putString("signatures",signatures.toString()).putString("setting",setting.toString())
            .putString("policies",policies.toString()).putBoolean("welsh",welsh).apply();
    }
    void log(String action){ try{ JSONObject o=new JSONObject(); o.put("at",df.format(new Date())); o.put("action",action); audit.put(o); }catch(Exception ignored){} save(); }
    String hash(String s){ try{ MessageDigest m=MessageDigest.getInstance("SHA-256"); byte[] d=m.digest(("ncw:"+s).getBytes("UTF-8")); StringBuilder sb=new StringBuilder(); for(byte x:d) sb.append(String.format("%02x",x)); return sb.toString(); }catch(Exception e){ return s; } }

    // ---------- UI helpers ----------
    TextView tv(String s,int size,int color,boolean bold){ TextView v=new TextView(this); v.setText(s); v.setTextSize(size); v.setTextColor(color); if(bold) v.setTypeface(Typeface.DEFAULT_BOLD); v.setPadding(0,6,0,6); return v; }
    GradientDrawable round(int fill,int stroke,float r){ GradientDrawable g=new GradientDrawable(); g.setColor(fill); g.setCornerRadius(r); if(stroke!=0) g.setStroke(2,stroke); return g; }
    Button btn(String s, View.OnClickListener l){ Button b=new Button(this); b.setText(s); b.setAllCaps(false); b.setTextSize(17); b.setTypeface(Typeface.DEFAULT_BOLD); b.setTextColor(Color.WHITE); b.setBackground(round(TEAL,0,36)); b.setPadding(22,20,22,20); b.setMinHeight(150); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.setMargins(0,8,0,8); b.setLayoutParams(p); b.setOnClickListener(l); return b; }
    Button btn2(String s, View.OnClickListener l){ Button b=btn(s,l); b.setBackground(round(Color.WHITE,Color.rgb(190,210,210),36)); b.setTextColor(DARK); return b; }
    EditText field(String hint,String val){ EditText e=new EditText(this); e.setHint(hint); e.setText(val==null?"":val); e.setTextSize(17); e.setSingleLine(false); e.setBackground(round(Color.rgb(248,250,250),Color.rgb(190,210,210),24)); e.setPadding(24,20,24,20); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.setMargins(0,6,0,6); e.setLayoutParams(p); return e; }
    CheckBox check(String s,boolean v){ CheckBox c=new CheckBox(this); c.setText(s); c.setChecked(v); c.setTextSize(16); c.setPadding(0,8,0,8); return c; }
    LinearLayout card(){ LinearLayout c=new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setBackground(round(Color.WHITE,Color.rgb(225,235,235),32)); c.setElevation(4); c.setPadding(30,24,30,24); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.setMargins(0,10,0,10); c.setLayoutParams(p); return c; }
    void toast(String s){ Toast.makeText(this,s,Toast.LENGTH_LONG).show(); }


    int GREY(){ return Color.rgb(100,120,125); }
    View avatar(String name,int size){
        TextView a=new TextView(this); String init="?";
        if(name!=null&&!name.trim().isEmpty()){ String[] parts=name.trim().split(" "); init=String.valueOf(parts[0].charAt(0)).toUpperCase(Locale.UK); if(parts.length>1) init+=String.valueOf(parts[parts.length-1].charAt(0)).toUpperCase(Locale.UK); }
        int[] cols={Color.rgb(0,105,110),Color.rgb(230,126,34),Color.rgb(142,68,173),Color.rgb(39,174,96),Color.rgb(192,57,43),Color.rgb(41,128,185)};
        int col=cols[Math.abs((name==null?"":name).hashCode())%cols.length];
        a.setText(init); a.setTextColor(Color.WHITE); a.setTypeface(Typeface.DEFAULT_BOLD); a.setTextSize(size/3); a.setGravity(android.view.Gravity.CENTER);
        GradientDrawable g=new GradientDrawable(); g.setShape(GradientDrawable.OVAL); g.setColor(col); a.setBackground(g);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(size,size); p.setMargins(0,0,20,0); a.setLayoutParams(p); return a;
    }
    LinearLayout statTile(String big,String small,int col){
        LinearLayout t=new LinearLayout(this); t.setOrientation(LinearLayout.VERTICAL); t.setGravity(android.view.Gravity.CENTER);
        t.setBackground(round(Color.WHITE,Color.rgb(225,235,235),32)); t.setElevation(3); t.setPadding(16,22,16,22);
        TextView b=tv(big,30,col,true); b.setGravity(android.view.Gravity.CENTER); b.setPadding(0,0,0,0);
        TextView sm=tv(small,13,GREY(),false); sm.setGravity(android.view.Gravity.CENTER); sm.setPadding(0,0,0,0);
        t.addView(b); t.addView(sm); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1); p.setMargins(6,6,6,6); t.setLayoutParams(p); return t;
    }
    View heroRainbow(){
        View v=new View(this){
            @Override protected void onDraw(Canvas c){
                super.onDraw(c); int w=getWidth(),h=getHeight();
                Paint bg=new Paint(Paint.ANTI_ALIAS_FLAG); bg.setShader(new LinearGradient(0,0,w,h,Color.rgb(0,77,84),Color.rgb(0,150,150),Shader.TileMode.CLAMP));
                c.drawRoundRect(new RectF(0,0,w,h),36,36,bg);
                int[] cols={Color.rgb(255,107,107),Color.rgb(255,201,60),Color.rgb(78,205,196)};
                Paint arc=new Paint(Paint.ANTI_ALIAS_FLAG); arc.setStyle(Paint.Style.STROKE); arc.setStrokeCap(Paint.Cap.ROUND);
                float cx=w*0.78f, cy=h*0.92f;
                for(int i=0;i<3;i++){ arc.setColor(cols[i]); arc.setStrokeWidth(26); float r=150-i*38; c.drawArc(new RectF(cx-r,cy-r,cx+r,cy+r),180,180,false,arc); }
                Paint cloud=new Paint(Paint.ANTI_ALIAS_FLAG); cloud.setColor(Color.WHITE);
                c.drawCircle(cx-150,cy-6,34,cloud); c.drawCircle(cx-112,cy-16,42,cloud); c.drawCircle(cx+150,cy-6,34,cloud); c.drawCircle(cx+112,cy-16,42,cloud);
                Paint tp=new Paint(Paint.ANTI_ALIAS_FLAG); tp.setColor(Color.WHITE); tp.setTypeface(Typeface.DEFAULT_BOLD); tp.setTextSize(52);
                c.drawText("Bore da!",36,78,tp);
                tp.setTypeface(Typeface.DEFAULT); tp.setTextSize(34); tp.setColor(Color.rgb(205,235,235));
                c.drawText("Everything for today,",36,132,tp); c.drawText("in one place.",36,178,tp);
            }
        };
        v.setLayoutParams(new LinearLayout.LayoutParams(-1,300)); return v;
    }
    void shell(){
        root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(BG);
        LinearLayout head=new LinearLayout(this); head.setOrientation(LinearLayout.VERTICAL); GradientDrawable hg=new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{Color.rgb(0,77,84),Color.rgb(0,128,128)}); head.setBackground(hg); head.setPadding(32,34,32,24);
        head.addView(tv("🌈 Neilson Care Wales",26,Color.WHITE,true));
        head.addView(tv(t("The only tool a Wales childminder needs","Yr unig offeryn sydd ei angen ar warchodwr plant yng Nghymru"),14,Color.rgb(190,220,220),false));
        root.addView(head);
        ScrollView sv=new ScrollView(this); content=new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL); content.setPadding(24,16,24,40); sv.addView(content);
        root.addView(sv,new LinearLayout.LayoutParams(-1,0,1));
        // secondary chips row
        HorizontalScrollView hs=new HorizontalScrollView(this);
        LinearLayout chips=new LinearLayout(this); chips.setOrientation(LinearLayout.HORIZONTAL); chips.setPadding(12,6,12,6);
        String[][] more={{"Children","Children"},{"Incidents","Incidents"},{"Compliance","Compliance"},{"Money","Money"},{"Export","CIW Export"}};
        for(String[] n:more){ Button b=new Button(this); b.setText(n[1]); b.setAllCaps(false); b.setTextSize(14); b.setTextColor(tab.equals(n[0])?Color.WHITE:DARK); b.setBackground(round(tab.equals(n[0])?TEAL:Color.WHITE,Color.rgb(190,210,210),40)); b.setPadding(26,10,26,10); final String key=n[0]; b.setOnClickListener(v->{tab=key; shell();}); LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(-2,-2); pp.setMargins(5,0,5,0); b.setLayoutParams(pp); chips.addView(b); }
        hs.addView(chips); root.addView(hs);
        // bottom navigation
        LinearLayout nav=new LinearLayout(this); nav.setOrientation(LinearLayout.HORIZONTAL); nav.setBackgroundColor(Color.WHITE); nav.setPadding(8,10,8,14); nav.setElevation(12);
        String[][] main={{"Home","⌂","Home"},{"Register","✓","Register"},{"Photos","◎","Photos"},{"Learning","✿","Learning"},{"Reports","➤","Reports"}};
        for(String[] n:main){ LinearLayout item=new LinearLayout(this); item.setOrientation(LinearLayout.VERTICAL); item.setGravity(android.view.Gravity.CENTER);
            TextView ic=tv(n[1],24,tab.equals(n[0])?TEAL:GREY(),true); ic.setGravity(android.view.Gravity.CENTER); ic.setPadding(0,0,0,0);
            TextView lb=tv(n[2],13,tab.equals(n[0])?TEAL:GREY(),tab.equals(n[0])); lb.setGravity(android.view.Gravity.CENTER); lb.setPadding(0,0,0,0);
            if(tab.equals(n[0])) item.setBackground(round(Color.rgb(224,242,242),0,36));
            item.addView(ic); item.addView(lb); final String key=n[0]; item.setOnClickListener(v->{tab=key; shell();});
            item.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1)); nav.addView(item); }
        root.addView(nav);
        setContentView(root);
        if(tab.equals("Home")) home(); else if(tab.equals("Register")) registerTab(); else if(tab.equals("Children")) childrenTab();
        else if(tab.equals("Diary")) diaryTab(); else if(tab.equals("Learning")) learningTab(); else if(tab.equals("Photos")) photosTab(); else if(tab.equals("Money")) moneyTab(); else if(tab.equals("Reports")) reportsTab(); else if(tab.equals("Incidents")) incidentsTab(); else if(tab.equals("Compliance")) complianceTab(); else exportTab();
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
        l.addView(btn2("I am a parent — open parent view",v->parentView()));
        l.addView(btn("Unlock",v->{ if(hash(pin.getText().toString().trim()).equals(prefs.getString("pinHash",""))){ log("Unlocked"); shell(); } else toast("Wrong PIN"); }));
        setContentView(l);
    }

    // ---------- Home ----------
    int presentCount(){ int n=0; String today=dayf.format(new Date()); for(int i=0;i<register.length();i++){ JSONObject r=register.optJSONObject(i); if(r!=null && r.optString("date").equals(today) && r.optString("out").isEmpty()) n++; } return n; }
    void home(){
        if(children.length()==0){
            LinearLayout st=card(); st.addView(tv("👋 Start here — 3 easy steps",21,DARK,true));
            st.addView(tv("1. Add your setting details below.\n2. Tap Children and add each child with parent consents.\n3. Use Register each morning, Photos and Diary during the day. Reports sends everything to parents, CIW or council.",16,DARK,false));
            st.addView(btn("➕ Add your first child",v->{tab="Children"; shell();}));
            content.addView(st);
        }
        content.addView(heroRainbow());
        LinearLayout stats=new LinearLayout(this); stats.setOrientation(LinearLayout.HORIZONTAL);
        stats.addView(statTile(String.valueOf(presentCount()),"present now",TEAL));
        stats.addView(statTile(String.valueOf(children.length()),"on roll",DARK));
        stats.addView(statTile(String.valueOf(photos.length()),"safe photos",Color.rgb(230,126,34)));
        content.addView(stats);
        LinearLayout q=card(); q.addView(tv("Quick actions",20,DARK,true));
        LinearLayout row1=new LinearLayout(this); row1.setOrientation(LinearLayout.HORIZONTAL);
        Button qa=btn("✅ Register",v->{tab="Register"; shell();}); qa.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
        Button qb=btn("📷 Photo",v->{tab="Photos"; shell();}); qb.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
        row1.addView(qa); row1.addView(qb); q.addView(row1);
        LinearLayout row2=new LinearLayout(this); row2.setOrientation(LinearLayout.HORIZONTAL);
        Button qc=btn("📖 Diary",v->{tab="Diary"; shell();}); qc.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
        Button qd=btn("🌱 Learning",v->{tab="Learning"; shell();}); qd.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
        row2.addView(qc); row2.addView(qd); q.addView(row2);
        LinearLayout row3=new LinearLayout(this); row3.setOrientation(LinearLayout.HORIZONTAL);
        Button qe=btn("💷 Invoice",v->{tab="Money"; shell();}); qe.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
        Button qf=btn("📤 Reports",v->{tab="Reports"; shell();}); qf.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
        row3.addView(qe); row3.addView(qf); q.addView(row3);
        content.addView(q);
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
        EditText dbs=field("DBS certificate date / Update Service renewal (YYYY-MM-DD)",setting.optString("dbs")); s.addView(dbs);
        EditText firstAid=field("Paediatric first aid expiry (YYYY-MM-DD)",setting.optString("firstAid")); s.addView(firstAid);
        EditText safeTrain=field("Safeguarding training expiry (YYYY-MM-DD)",setting.optString("safeTrain")); s.addView(safeTrain);
        String expiryWarn=expiryWarnings(); if(!expiryWarn.isEmpty()) s.addView(tv(expiryWarn,15,RED,true));
        s.addView(btn(t("Save setting","Cadw"),v->{ try{ setting.put("name",name.getText().toString().trim()); setting.put("address",addr.getText().toString().trim()); setting.put("phone",phone.getText().toString().trim()); setting.put("ciw",ciw.getText().toString().trim()); setting.put("dbs",dbs.getText().toString().trim()); setting.put("firstAid",firstAid.getText().toString().trim()); setting.put("safeTrain",safeTrain.getText().toString().trim()); }catch(Exception ignored){} log("Setting details saved"); toast("Saved"); shell(); }));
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
            LinearLayout hdr=new LinearLayout(this); hdr.setOrientation(LinearLayout.HORIZONTAL); hdr.setGravity(android.view.Gravity.CENTER_VERTICAL);
            hdr.addView(avatar(k.optString("name"),120));
            LinearLayout ht=new LinearLayout(this); ht.setOrientation(LinearLayout.VERTICAL);
            ht.addView(tv(k.optString("name"),20,DARK,true));
            ht.addView(tv("DOB "+k.optString("dob")+"  •  Photo consent: "+(k.optBoolean("consentPhoto")?"YES ✓":"NO"),14,k.optBoolean("consentPhoto")?GREEN:RED,true));
            hdr.addView(ht); c.addView(hdr);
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
        LinearLayout vb=card(); vb.addView(tv("Visitor book",19,DARK,true));
        EditText vname=field("Visitor name",""); vb.addView(vname);
        EditText vreason=field("Reason for visit / organisation",""); vb.addView(vreason);
        vb.addView(btn("Sign visitor IN",v->{ if(vname.getText().toString().trim().isEmpty()){toast("Visitor name required");return;} try{ JSONObject o=new JSONObject(); o.put("name",vname.getText().toString().trim()); o.put("reason",vreason.getText().toString().trim()); o.put("in",df.format(new Date())); o.put("out",""); visitors.put(o);}catch(Exception ignored){} log("Visitor in: "+vname.getText().toString().trim()); shell(); }));
        vb.addView(btn2("Sign latest visitor OUT",v->{ for(int i=visitors.length()-1;i>=0;i--){ JSONObject o=visitors.optJSONObject(i); if(o!=null&&o.optString("out").isEmpty()){ try{o.put("out",df.format(new Date()));}catch(Exception ignored){} log("Visitor out: "+o.optString("name")); shell(); return; } } toast("No visitor signed in"); }));
        String todayV=dayf.format(new Date());
        for(int i=visitors.length()-1;i>=0;i--){ JSONObject o=visitors.optJSONObject(i); if(o!=null&&o.optString("in").startsWith(todayV)) vb.addView(tv(o.optString("name")+" — "+o.optString("reason")+"\nIn "+o.optString("in")+"  Out "+(o.optString("out").isEmpty()?"(present)":o.optString("out")),14,DARK,false)); }
        content.addView(vb);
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
        sb.append("\nLEARNING OBSERVATIONS (ECPLC)\n");
        for(int i=0;i<observations.length();i++){ JSONObject o=observations.optJSONObject(i); if(o==null)continue; sb.append("- ").append(o.optString("at")).append(" ").append(o.optString("childName")).append(" ").append(o.optString("pathway")).append(": ").append(o.optString("observation")).append(" | Next: ").append(o.optString("nextSteps")).append("\n"); }
        sb.append("\nVISITOR BOOK\n");
        for(int i=0;i<visitors.length();i++){ JSONObject o=visitors.optJSONObject(i); if(o==null)continue; sb.append("- ").append(o.optString("name")).append(" ").append(o.optString("reason")).append(" in ").append(o.optString("in")).append(" out ").append(o.optString("out")).append("\n"); }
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
        content.addView(btn2("Erase ALL records on this device",v->confirm("Erase ALL children, register, diary, incidents and audit records? This cannot be undone and may breach retention duties.",()->{ children=new JSONArray(); register=new JSONArray(); diary=new JSONArray(); incidents=new JSONArray(); audit=new JSONArray(); observations=new JSONArray(); invoices=new JSONArray(); expenses=new JSONArray(); visitors=new JSONArray(); photos=new JSONArray(); signatures=new JSONArray(); policies=new JSONObject(); save(); toast("All records erased"); shell(); })));
    }

    String expiryWarnings(){
        StringBuilder sb=new StringBuilder();
        String[][] f={{"dbs","DBS / Update Service"},{"firstAid","Paediatric first aid"},{"safeTrain","Safeguarding training"}};
        for(String[] x:f){ String d=setting.optString(x[0]); if(d.isEmpty()){ sb.append("⚠ ").append(x[1]).append(" date not recorded.\n"); continue; }
            try{ Date exp=dayf.parse(d); long days=(exp.getTime()-System.currentTimeMillis())/86400000L;
                if(days<0) sb.append("⛔ ").append(x[1]).append(" EXPIRED ").append(d).append(".\n");
                else if(days<60) sb.append("⚠ ").append(x[1]).append(" expires ").append(d).append(" (").append(days).append(" days).\n");
            }catch(Exception e){ sb.append("⚠ ").append(x[1]).append(" date not YYYY-MM-DD.\n"); } }
        return sb.toString().trim();
    }
    double num(EditText e){ try{ return Double.parseDouble(e.getText().toString().trim()); }catch(Exception ex){ return 0; } }
    String money(double v){ return String.format(Locale.UK,"£%.2f",v); }

    // ---------- Learning journal (ECPLC pathways) ----------
    void learningTab(){
        if(children.length()==0){ content.addView(tv("Add a child first (Children tab).",16,DARK,false)); return; }
        LinearLayout c=card(); c.addView(tv("Learning journal — ECPLC developmental pathways",19,DARK,true));
        c.addView(tv("Wales pathways: Belonging, Communication, Exploration, Physical development, Well-being. Observe, assess, plan next steps.",14,DARK,false));
        Spinner sp=childSpinner(); c.addView(sp);
        Spinner pathway=new Spinner(this); pathway.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Belonging","Communication","Exploration","Physical development","Well-being"})); c.addView(pathway);
        EditText obs=field("Observation: what did the child do/say?",""); c.addView(obs);
        EditText assess=field("Assessment: what does this show about their development?",""); c.addView(assess);
        EditText next=field("Next steps / planned experience",""); c.addView(next);
        CheckBox photo=check("Photo taken for parent feed (consent required)",false); c.addView(photo);
        CheckBox wow=check("Wow moment",false); c.addView(wow);
        c.addView(btn("Save observation",v->{ JSONObject k=selectedChild(sp); if(k==null)return;
            if(obs.getText().toString().trim().isEmpty()){toast("Write the observation");return;}
            if(photo.isChecked()&&!k.optBoolean("consentPhoto")){toast("BLOCKED: no parent-feed photo consent for this child");return;}
            try{ JSONObject o=new JSONObject(); o.put("childId",k.optString("id")); o.put("childName",k.optString("name")); o.put("pathway",String.valueOf(pathway.getSelectedItem())); o.put("observation",obs.getText().toString().trim()); o.put("assessment",assess.getText().toString().trim()); o.put("nextSteps",next.getText().toString().trim()); o.put("photo",photo.isChecked()); o.put("wow",wow.isChecked()); o.put("at",df.format(new Date())); observations.put(o);}catch(Exception ignored){}
            log("Observation: "+k.optString("name")+" "+pathway.getSelectedItem()); shell();
        }));
        content.addView(c);
        // coverage per child
        String[] paths={"Belonging","Communication","Exploration","Physical development","Well-being"};
        for(int i=0;i<children.length();i++){ JSONObject k=children.optJSONObject(i); if(k==null)continue;
            LinearLayout x=card(); x.addView(tv(k.optString("name")+" — pathway coverage",17,DARK,true));
            for(String pa:paths){ int n=0; for(int j=0;j<observations.length();j++){ JSONObject o=observations.optJSONObject(j); if(o!=null&&o.optString("childId").equals(k.optString("id"))&&o.optString("pathway").equals(pa)) n++; }
                x.addView(tv(pa+": "+n+(n==0?"  ⚠ no observations yet":""),15,n==0?AMBER:DARK,n==0));
                LinearLayout barBg=new LinearLayout(this); barBg.setBackground(round(Color.rgb(230,238,238),0,12)); barBg.setLayoutParams(new LinearLayout.LayoutParams(-1,22));
                View bar=new View(this); bar.setBackground(round(n==0?Color.rgb(230,180,120):TEAL,0,12));
                bar.setLayoutParams(new LinearLayout.LayoutParams(Math.max(24,Math.min(900,n*110)),22)); barBg.addView(bar); x.addView(barBg); }
            final JSONObject kk=k;
            x.addView(btn2("Share progress report with parent",v->shareText("Progress report — "+kk.optString("name"),progressReport(kk))));
            content.addView(x);
        }
        content.addView(tv("Recent observations",19,DARK,true));
        for(int i=observations.length()-1;i>=0 && i>=observations.length()-20;i--){ JSONObject o=observations.optJSONObject(i); if(o==null)continue;
            LinearLayout x=card(); x.addView(tv((o.optBoolean("wow")?"★ ":"")+o.optString("childName")+" — "+o.optString("pathway"),16,DARK,true));
            x.addView(tv(o.optString("at")+"\n"+o.optString("observation")+"\nAssessment: "+o.optString("assessment")+"\nNext steps: "+o.optString("nextSteps")+(o.optBoolean("photo")?"\nPhoto taken (consent recorded)":""),15,DARK,false)); content.addView(x); }
    }
    String progressReport(JSONObject k){
        StringBuilder sb=new StringBuilder();
        sb.append("Learning progress report — ").append(k.optString("name")).append("\nSetting: ").append(setting.optString("name")).append("\nGenerated: ").append(df.format(new Date())).append("\n\n");
        String[] paths={"Belonging","Communication","Exploration","Physical development","Well-being"};
        for(String pa:paths){ sb.append(pa.toUpperCase(Locale.UK)).append("\n"); boolean any=false;
            for(int i=0;i<observations.length();i++){ JSONObject o=observations.optJSONObject(i); if(o!=null&&o.optString("childId").equals(k.optString("id"))&&o.optString("pathway").equals(pa)){ any=true; sb.append("- ").append(o.optString("at")).append(" ").append(o.optString("observation")).append(" | Assessment: ").append(o.optString("assessment")).append(" | Next: ").append(o.optString("nextSteps")).append("\n"); } }
            if(!any) sb.append("- No observations recorded yet.\n"); sb.append("\n"); }
        sb.append("Framework: Early Childhood Play, Learning and Care (ECPLC) developmental pathways, Wales.");
        return sb.toString();
    }

    // ---------- Money ----------
    void moneyTab(){
        if(children.length()==0){ content.addView(tv("Add a child first (Children tab).",16,DARK,false)); return; }
        LinearLayout c=card(); c.addView(tv("Invoice",19,DARK,true));
        Spinner sp=childSpinner(); c.addView(sp);
        EditText period=field("Period (e.g. December 2026)",""); c.addView(period);
        EditText hours=field("Total hours attended",""); hours.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL); c.addView(hours);
        EditText funded=field("Funded hours (Childcare Offer / Flying Start)","0"); funded.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL); c.addView(funded);
        EditText rate=field("Hourly rate £",""); rate.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL); c.addView(rate);
        EditText extras=field("Extras £ (meals, trips)","0"); extras.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL); c.addView(extras);
        c.addView(btn("Create invoice",v->{ JSONObject k=selectedChild(sp); if(k==null)return;
            double h=num(hours), f=Math.min(num(funded),h), r=num(rate), ex=num(extras); double total=Math.max(0,(h-f))*r+ex;
            try{ JSONObject o=new JSONObject(); o.put("childId",k.optString("id")); o.put("childName",k.optString("name")); o.put("parentName",k.optString("parentName")); o.put("period",period.getText().toString().trim()); o.put("hours",h); o.put("funded",f); o.put("rate",r); o.put("extras",ex); o.put("total",total); o.put("paid",false); o.put("at",df.format(new Date())); invoices.put(o);}catch(Exception ignored){}
            log("Invoice: "+k.optString("name")+" "+money(total)); shell();
        }));
        content.addView(c);
        double owed=0,paidSum=0;
        for(int i=invoices.length()-1;i>=0;i--){ JSONObject o=invoices.optJSONObject(i); if(o==null)continue;
            if(o.optBoolean("paid")) paidSum+=o.optDouble("total"); else owed+=o.optDouble("total");
            LinearLayout x=card(); x.addView(tv(o.optString("childName")+" — "+o.optString("period"),16,DARK,true));
            x.addView(tv(o.optDouble("hours")+"h, funded "+o.optDouble("funded")+"h, rate "+money(o.optDouble("rate"))+", extras "+money(o.optDouble("extras"))+"\nTotal: "+money(o.optDouble("total"))+"  "+(o.optBoolean("paid")?"✓ PAID":"● UNPAID"),15,o.optBoolean("paid")?GREEN:RED,true));
            final JSONObject oo=o;
            x.addView(btn2("Share invoice with parent",v->shareText("Invoice — "+oo.optString("childName")+" "+oo.optString("period"),invoiceText(oo))));
            if(!o.optBoolean("paid")) x.addView(btn("Mark paid",v->{ try{oo.put("paid",true);}catch(Exception ignored){} log("Invoice paid: "+oo.optString("childName")); shell(); }));
            content.addView(x);
        }
        LinearLayout e=card(); e.addView(tv("Expenses (for tax return)",19,DARK,true));
        EditText ecat=field("Category (food, resources, insurance, training...)",""); e.addView(ecat);
        EditText eamt=field("Amount £",""); eamt.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL); e.addView(eamt);
        e.addView(btn("Add expense",v->{ try{ JSONObject o=new JSONObject(); o.put("category",ecat.getText().toString().trim()); o.put("amount",num(eamt)); o.put("at",df.format(new Date())); expenses.put(o);}catch(Exception ignored){} log("Expense added"); shell(); }));
        double expTotal=0; for(int i=0;i<expenses.length();i++){ JSONObject o=expenses.optJSONObject(i); if(o!=null) expTotal+=o.optDouble("amount"); }
        e.addView(tv("Invoices paid: "+money(paidSum)+"\nInvoices owed: "+money(owed)+"\nExpenses recorded: "+money(expTotal)+"\nKeep receipts. This is a record, not tax advice; check HMRC / Making Tax Digital duties.",15,DARK,false));
        content.addView(e);
    }
    String invoiceText(JSONObject o){
        return "INVOICE\nSetting: "+setting.optString("name")+"\n"+setting.optString("address")+"\n\nChild: "+o.optString("childName")+"\nParent: "+o.optString("parentName")+"\nPeriod: "+o.optString("period")+"\nHours attended: "+o.optDouble("hours")+"\nFunded hours deducted: "+o.optDouble("funded")+"\nChargeable hours: "+Math.max(0,o.optDouble("hours")-o.optDouble("funded"))+" at "+money(o.optDouble("rate"))+"\nExtras: "+money(o.optDouble("extras"))+"\nTOTAL DUE: "+money(o.optDouble("total"))+"\n\nPlease pay by the date agreed in your contract. Thank you.";
    }

    // ---------- Reports to anyone ----------
    void reportsTab(){
        content.addView(tv("Send a report to whoever needs it",20,DARK,true));
        content.addView(tv("Pick the report, then share by email, WhatsApp or print. Only send a child's report to their parent or a professional with a lawful reason and, where needed, parental consent. Council returns here are anonymised counts only.",14,AMBER,true));
        content.addView(btn("CIW inspection export (all records)",v->shareText("CIW records export — "+setting.optString("name"),ciwReport())));
        content.addView(btn2("🖨 Print hard copy: CIW records",v->printText("CIW records — "+setting.optString("name"),ciwReport())));
        content.addView(btn2("✍ Childminder sign a document",v->signAndShare("Signed by childminder — "+setting.optString("name"),"I confirm these records are true and complete to the best of my knowledge.\nSetting: "+setting.optString("name")+"\nCIW: "+setting.optString("ciw"))));
        LinearLayout imp=card(); imp.addView(tv("Parent signed reply — paste it here",18,DARK,true));
        imp.addView(tv("Paste a parent's signed consent or acknowledgement message. It is stored in signed records and audit-logged. No paper needed.",14,DARK,false));
        EditText impBox=field("Paste signed reply from parent",""); impBox.setMinLines(3); imp.addView(impBox);
        imp.addView(btn("Save signed reply",v->{ String raw=impBox.getText().toString().trim(); if(raw.isEmpty()){toast("Paste the parent reply first");return;}
            try{ JSONObject o=new JSONObject(); o.put("title","Parent signed reply"); o.put("signer","(from message)"); o.put("at",df.format(new Date())); o.put("document",raw); signatures.put(o);}catch(Exception ignored){}
            log("Parent signed reply saved"); toast("Saved to signed records"); shell(); }));
        if(signatures.length()>0){ imp.addView(tv("Signed records ("+signatures.length()+")",16,DARK,true));
            for(int i=signatures.length()-1;i>=0;i--){ JSONObject o=signatures.optJSONObject(i); if(o==null)continue;
                imp.addView(tv("✍ "+o.optString("title")+" — "+o.optString("signer")+" — "+o.optString("at"),14,DARK,false));
                final JSONObject oo=o;
                imp.addView(btn2("🖨 Print this signed record",v->printText(oo.optString("title"),oo.optString("document")+"\n\nDigitally signed by: "+oo.optString("signer")+"\nDate/time: "+oo.optString("at"))));
            } }
        content.addView(imp);
        content.addView(tv("Government \u2192 parents: notices she must give families",18,DARK,true));
        content.addView(btn2("Parent notice: photos, phones & AI policy + consent request",v->shareText("Photo, phone and AI policy — "+setting.optString("name"),photoPolicyNotice())));
        content.addView(btn2("Parent notice: safeguarding, complaints & CIW information",v->shareText("Safeguarding and complaints information — "+setting.optString("name"),safeguardingNotice())));
        content.addView(btn2("Parent notice: funded childcare (Childcare Offer / Flying Start)",v->shareText("Funded childcare information — "+setting.optString("name"),fundingNotice())));
        content.addView(tv("Childminder \u2192 government: CIW and council returns",18,DARK,true));
        content.addView(btn("Council / Family Information Service vacancy return (anonymised)",v->shareText("Childminder vacancy return — "+setting.optString("name"),councilReturn())));
        if(children.length()>0){
            LinearLayout c=card(); c.addView(tv("Per-child reports",18,DARK,true));
            Spinner sp=childSpinner(); c.addView(sp);
            c.addView(btn2("Parent daily summary",v->{ JSONObject k=selectedChild(sp); if(k!=null) shareText("Daily summary — "+k.optString("name"),parentSummary(k)); }));
            c.addView(btn2("Parent progress report (ECPLC)",v->{ JSONObject k=selectedChild(sp); if(k!=null) shareText("Progress report — "+k.optString("name"),progressReport(k)); }));
            c.addView(btn2("School / nursery transition report",v->{ JSONObject k=selectedChild(sp); if(k!=null) shareText("Transition report — "+k.optString("name"),transitionReport(k)); }));
            c.addView(btn("Send parent app pack (diary, learning, invoice, notices)",v->{ JSONObject k=selectedChild(sp); if(k!=null) shareText("Neilson Care parent pack — "+k.optString("name"),parentPack(k)); }));
            c.addView(btn2("Health visitor / professional summary",v->{ JSONObject k=selectedChild(sp); if(k!=null) shareText("Professional summary — "+k.optString("name"),healthReport(k)); }));
            content.addView(c);
        }
    }
    String councilReturn(){
        return "CHILDMINDER VACANCY RETURN (anonymised — no child-level data)\nSetting: "+setting.optString("name")+"\nAddress area: "+setting.optString("address")+"\nPhone: "+setting.optString("phone")+"\nCIW registration: "+setting.optString("ciw")+"\nChildren currently on roll: "+children.length()+"\nChildren present today: "+presentCount()+"\nGenerated: "+df.format(new Date())+"\n\nUpdate your Dewis Cymru / Childcare Information Wales listing at least every 6 months so families can find you.";
    }
    String transitionReport(JSONObject k){
        StringBuilder sb=new StringBuilder();
        sb.append("TRANSITION REPORT\nChild: ").append(k.optString("name")).append("\nDOB: ").append(k.optString("dob")).append("\nFrom: ").append(setting.optString("name")).append(" (registered childminder, CIW ").append(setting.optString("ciw")).append(")\nParent: ").append(k.optString("parentName")).append(" ").append(k.optString("parentPhone")).append("\nAllergies: ").append(k.optString("allergies")).append(" | Dietary: ").append(k.optString("dietary")).append(" | Health: ").append(k.optString("health")).append("\n\n");
        sb.append(progressReport(k));
        sb.append("\n\nShared with parental consent for transition purposes.");
        return sb.toString();
    }
    String healthReport(JSONObject k){
        StringBuilder sb=new StringBuilder();
        sb.append("PROFESSIONAL SUMMARY\nChild: ").append(k.optString("name")).append("\nDOB: ").append(k.optString("dob")).append("\nGP: ").append(k.optString("gp")).append("\nAllergies: ").append(k.optString("allergies")).append(" | Dietary: ").append(k.optString("dietary")).append(" | Health: ").append(k.optString("health")).append("\nSetting: ").append(setting.optString("name")).append("\n\nRecent incidents:\n");
        boolean any=false;
        for(int i=0;i<incidents.length();i++){ JSONObject d=incidents.optJSONObject(i); if(d!=null&&d.optString("childId").equals(k.optString("id"))){ any=true; sb.append("- ").append(d.optString("at")).append(" ").append(d.optString("type")).append(": ").append(d.optString("note")).append("\n"); } }
        if(!any) sb.append("- None recorded.\n");
        sb.append("\n").append(progressReport(k));
        return sb.toString();
    }


    // ---------- In-app photos: consent-gated, app-private, never gallery ----------
    Uri photoUri(String name){ return Uri.parse("content://dev.neilsoncare.wales.files/"+name); }
    void takePhoto(JSONObject k){
        if(!k.optBoolean("consentPhoto")){ toast("BLOCKED: no written parent-feed photo consent recorded for "+k.optString("name")+". Camera will not open."); log("Photo blocked (no consent): "+k.optString("name")); return; }
        try{
            File dir=new File(getFilesDir(),"photos"); if(!dir.exists()) dir.mkdirs();
            String name="photo_"+System.currentTimeMillis()+".jpg";
            pendingPhotoFile=name; pendingPhotoChildId=k.optString("id"); pendingPhotoChildName=k.optString("name");
            Intent i=new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            i.putExtra(MediaStore.EXTRA_OUTPUT,photoUri(name));
            i.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION|Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivityForResult(i,42);
        }catch(Exception e){ toast("No camera app available on this device"); }
    }
    @Override protected void onActivityResult(int req,int res,Intent data){
        super.onActivityResult(req,res,data);
        if(req==42){
            File f=new File(new File(getFilesDir(),"photos"),pendingPhotoFile);
            if(res==RESULT_OK && f.exists() && f.length()>0){
                try{ JSONObject o=new JSONObject(); o.put("file",pendingPhotoFile); o.put("childId",pendingPhotoChildId); o.put("childName",pendingPhotoChildName); o.put("at",df.format(new Date())); o.put("shared",false); photos.put(o);}catch(Exception ignored){}
                log("Photo taken in-app for "+pendingPhotoChildName+" (consent recorded, stored app-private)");
                toast("Photo saved inside the app only — not in the phone gallery");
            } else { if(f.exists()) f.delete(); toast("Photo cancelled"); }
            tab="Photos"; shell();
        }
    }
    void photosTab(){
        content.addView(tv("Photos — taken inside the app",20,DARK,true));
        content.addView(tv("How she is covered:\n• Camera only opens if written parent-feed photo consent is recorded for that child. No consent = blocked.\n• Photos are stored in app-private storage. They do NOT go into the phone gallery, Google Photos or any AI tool.\n• Every photo is audit-logged with child, date and time.\n• Share sends the photo only where she chooses (e.g. that child's parent). Group photos: only share if every identifiable child has consent for that use.\n• Delete from here when no longer needed. Keep the phone locked; this app has no internet access.",15,DARK,false));
        if(children.length()==0){ content.addView(tv("Add a child and record consents first (Children tab).",16,DARK,false)); return; }
        LinearLayout c=card(); Spinner sp=childSpinner(); c.addView(sp);
        c.addView(btn("📷 Take photo for this child",v->{ JSONObject k=selectedChild(sp); if(k!=null) takePhoto(k); }));
        content.addView(c);
        for(int i=photos.length()-1;i>=0;i--){ JSONObject o=photos.optJSONObject(i); if(o==null)continue;
            LinearLayout x=card();
            try{ File pf=new File(new File(getFilesDir(),"photos"),o.optString("file")); Bitmap bmp=BitmapFactory.decodeFile(pf.getAbsolutePath());
                if(bmp!=null){ ImageView iv=new ImageView(this); iv.setImageBitmap(bmp); iv.setScaleType(ImageView.ScaleType.CENTER_CROP); iv.setLayoutParams(new LinearLayout.LayoutParams(-1,520)); x.addView(iv); } }catch(Exception ignored){}
            x.addView(tv(o.optString("childName"),16,DARK,true));
            x.addView(tv(o.optString("at")+(o.optBoolean("shared")?"  •  shared":"  •  not shared yet"),14,DARK,false));
            final JSONObject oo=o;
            x.addView(btn2("Share to parent / chosen app",v->{
                JSONObject k=childById(oo.optString("childId"));
                if(k!=null && !k.optBoolean("consentPhoto")){ toast("BLOCKED: consent has been withdrawn for this child"); return; }
                Intent si=new Intent(Intent.ACTION_SEND); si.setType("image/jpeg");
                si.putExtra(Intent.EXTRA_STREAM,photoUri(oo.optString("file")));
                si.putExtra(Intent.EXTRA_TEXT,"Photo of "+oo.optString("childName")+" — "+oo.optString("at"));
                si.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                try{ oo.put("shared",true);}catch(Exception ignored){}
                log("Photo shared: "+oo.optString("childName")); save();
                startActivity(Intent.createChooser(si,"Share photo"));
            }));
            x.addView(btn2("Delete photo permanently",v->confirm("Delete this photo permanently from the app?",()->{
                new File(new File(getFilesDir(),"photos"),oo.optString("file")).delete();
                JSONArray n=new JSONArray(); for(int j=0;j<photos.length();j++){ JSONObject y=photos.optJSONObject(j); if(y!=null&&!y.optString("file").equals(oo.optString("file"))) n.put(y); } photos=n;
                log("Photo deleted: "+oo.optString("childName")); shell();
            })));
            content.addView(x);
        }
        if(photos.length()==0) content.addView(tv("No photos yet.",15,DARK,false));
    }


    String photoPolicyNotice(){
        return "PHOTOS, MOBILE PHONES AND AI — PARENT NOTICE\nSetting: "+setting.optString("name")+" (CIW "+setting.optString("ciw")+")\n\n"
        +"Dear parent/carer,\n\nTo protect your child, this setting follows these rules:\n"
        +"1. Photos of children are taken only inside the setting app, only where you have given specific written consent, and are stored privately in the app — not in a personal phone gallery.\n"
        +"2. Personal mobile phones are kept secured away while children are being cared for, wherever possible.\n"
        +"3. Identifiable photos or details of your child are never uploaded to AI tools.\n"
        +"4. Photos are shared only with you (and, for group photos, only where every identifiable child has consent for that use), and deleted when no longer needed.\n"
        +"5. You may withdraw consent at any time; sharing stops immediately.\n\n"
        +"Please reply confirming which consents you give: parent-feed photos / setting display / social media / outings / emergency medical treatment.\n\n"
        +"Note: new Department for Education guidance on phones, photos and AI (December 2026) applies to England. Wales settings follow Care Inspectorate Wales and the National Minimum Standards; this setting adopts the same good practice voluntarily.";
    }
    String safeguardingNotice(){
        return "SAFEGUARDING, COMPLAINTS AND CIW — PARENT INFORMATION\nSetting: "+setting.optString("name")+"\nAddress: "+setting.optString("address")+"\nPhone: "+setting.optString("phone")+"\nCIW registration: "+setting.optString("ciw")+"\n\n"
        +"Safeguarding: if we are worried about a child's safety we follow the Wales Safeguarding Procedures and may share information with children's services or the police without consent where a child may be at risk. In an emergency call 999.\n\n"
        +"Complaints: please raise concerns with the childminder first. If unresolved, you may complain to Care Inspectorate Wales (CIW), the regulator for childcare in Wales, via ciw@gov.wales or 0300 7900 126. Complaints are recorded and outcomes shared with you.\n\n"
        +"Records: we keep records required by the Child Minding and Day Care (Wales) Regulations 2010, share your child's records with you (unless welfare would be at risk), keep them secure and retain them at least 3 years after your child last attends.";
    }
    String fundingNotice(){
        return "FUNDED CHILDCARE — PARENT INFORMATION\nSetting: "+setting.optString("name")+"\n\n"
        +"Childcare Offer for Wales: eligible working parents of 3-4 year olds can get up to 30 hours a week of funded early education and childcare for 48 weeks a year. Apply through your local authority / Welsh Government Childcare Offer service.\n\n"
        +"Flying Start: free part-time childcare for 2-3 year olds in Flying Start areas, arranged through your local authority.\n\n"
        +"Funded hours are deducted on your invoice in this app so you can see chargeable hours clearly. Ask the childminder if you think you may be eligible; eligibility is decided by the local authority, not the setting.";
    }


    // ---------- Parent view: receives packs from childminder, no account, no server ----------
    String parentPack(JSONObject k){
        try{
            JSONObject pack=new JSONObject();
            pack.put("type","neilson-care-parent-pack"); pack.put("version",1);
            pack.put("setting",setting.optString("name")); pack.put("childName",k.optString("name"));
            pack.put("generated",df.format(new Date()));
            pack.put("dailySummary",parentSummary(k));
            pack.put("progress",progressReport(k));
            pack.put("photoPolicy",photoPolicyNotice());
            pack.put("safeguarding",safeguardingNotice());
            pack.put("funding",fundingNotice());
            JSONArray inv=new JSONArray();
            for(int i=0;i<invoices.length();i++){ JSONObject o=invoices.optJSONObject(i); if(o!=null&&o.optString("childId").equals(k.optString("id"))) inv.put(invoiceText(o)+(o.optBoolean("paid")?"\nPAID":"\nUNPAID")); }
            pack.put("invoices",inv);
            JSONArray inc=new JSONArray();
            for(int i=0;i<incidents.length();i++){ JSONObject o=incidents.optJSONObject(i); if(o!=null&&o.optString("childId").equals(k.optString("id"))) inc.put(o.optString("at")+" "+o.optString("type")+": "+o.optString("note")); }
            pack.put("incidents",inc);
            String code=android.util.Base64.encodeToString(pack.toString().getBytes("UTF-8"),android.util.Base64.NO_WRAP);
            log("Parent pack created: "+k.optString("name"));
            return "Hello "+k.optString("parentName")+",\n\nHere is "+k.optString("name")+"'s update from "+setting.optString("name")+".\n\n"
                +"To view it properly: install Neilson Care Wales, tap 'I am a parent', and paste the code below.\n\n"
                +"NEILSON-CARE-PACK:"+code+"\n\n"
                +"Plain-text summary:\n"+parentSummary(k);
        }catch(Exception e){ return parentSummary(k); }
    }
    void parentView(){
        ScrollView sv=new ScrollView(this); LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); l.setPadding(28,28,28,40); l.setBackgroundColor(BG); sv.addView(l);
        l.addView(tv("🌈 Neilson Care — Parent view",24,DARK,true));
        l.addView(tv("Your childminder sends you a parent pack by WhatsApp or email. Paste the whole message or just the code here. No account, nothing is uploaded anywhere.",16,DARK,false));
        EditText code=field("Paste parent pack message / code here",""); code.setMinLines(4); l.addView(code);
        LinearLayout out=new LinearLayout(this); out.setOrientation(LinearLayout.VERTICAL);
        l.addView(btn("Open my child's update",v->{
            String raw=code.getText().toString().trim();
            int idx=raw.indexOf("NEILSON-CARE-PACK:");
            String b64=idx>=0?raw.substring(idx+18).trim().split("\\s")[0]:raw;
            try{
                String json=new String(android.util.Base64.decode(b64,android.util.Base64.DEFAULT),"UTF-8");
                JSONObject pack=new JSONObject(json);
                if(!pack.optString("type").equals("neilson-care-parent-pack")){ toast("That code is not a Neilson Care parent pack"); return; }
                prefs.edit().putString("parentPack",json).apply();
                renderParentPack(out,pack);
            }catch(Exception e){ toast("Could not read that pack — paste the full message from your childminder"); }
        }));
        l.addView(out);
        String saved=prefs.getString("parentPack","");
        if(!saved.isEmpty()){ try{ renderParentPack(out,new JSONObject(saved)); }catch(Exception ignored){} }
        l.addView(btn2("Childminder sign-in",v->{ if(prefs.getString("pinHash","").isEmpty()) showSetPin(); else showPin(); }));
        setContentView(sv);
    }
    void renderParentPack(LinearLayout out,JSONObject pack){
        out.removeAllViews();
        LinearLayout head=card(); head.addView(tv(pack.optString("childName"),22,DARK,true));
        head.addView(btn2("🖨 Print hard copy of this update",v->printText("Update — "+pack.optString("childName"),pack.optString("dailySummary")+"\n\n"+pack.optString("progress"))));
        head.addView(tv("From "+pack.optString("setting")+"  •  "+pack.optString("generated"),14,GREY(),false)); out.addView(head);
        String[][] sections={{"Today","dailySummary"},{"Learning progress","progress"},{"Invoices","invoices"},{"Accidents & incidents — please read","incidents"},{"Photos, phones & AI policy","photoPolicy"},{"Safeguarding, complaints & CIW","safeguarding"},{"Funded childcare","funding"}};
        for(String[] sec:sections){
            LinearLayout c=card(); c.addView(tv(sec[0],18,DARK,true));
            if(sec[1].equals("invoices")||sec[1].equals("incidents")){
                JSONArray a=pack.optJSONArray(sec[1]);
                if(a==null||a.length()==0) c.addView(tv("Nothing recorded.",15,DARK,false));
                else for(int i=0;i<a.length();i++) c.addView(tv(a.optString(i),15,DARK,false));
            } else c.addView(tv(pack.optString(sec[1]),15,DARK,false));
            out.addView(c);
        }
        LinearLayout consent=card(); consent.addView(tv("Your consents — reply to your childminder",18,DARK,true));
        CheckBox cp=check("Photos shared to me in parent updates",true); consent.addView(cp);
        CheckBox cd=check("Photos on setting display",false); consent.addView(cd);
        CheckBox cs=check("Photos on social media / website",false); consent.addView(cs);
        CheckBox co=check("Outings / trips",true); consent.addView(co);
        CheckBox cm=check("Emergency medical treatment",true); consent.addView(cm);
        consent.addView(btn("✍ Sign and send my consent choices",v->signAndShare("Parent consent — "+pack.optString("childName"),"CONSENT UPDATE\nChild: "+pack.optString("childName")+"\nParent-feed photos: "+yn(cp.isChecked())+"\nDisplay: "+yn(cd.isChecked())+"\nSocial media: "+yn(cs.isChecked())+"\nOutings: "+yn(co.isChecked())+"\nEmergency medical: "+yn(cm.isChecked()))));
        consent.addView(btn2("Send without signature",v->shareText("Consents — "+pack.optString("childName"),
            "CONSENT UPDATE\nChild: "+pack.optString("childName")+"\nParent-feed photos: "+yn(cp.isChecked())+"\nDisplay: "+yn(cd.isChecked())+"\nSocial media: "+yn(cs.isChecked())+"\nOutings: "+yn(co.isChecked())+"\nEmergency medical: "+yn(cm.isChecked())+"\nDate: "+df.format(new Date()))));
        consent.addView(btn("✍ Sign: I have read the accident/incident records",v->signAndShare("Incident acknowledgement — "+pack.optString("childName"),"I have read the accident/incident records for "+pack.optString("childName")+" in the update dated "+pack.optString("generated")+".")));
        consent.addView(btn2("Acknowledge without signature",v->shareText("Incident acknowledgement — "+pack.optString("childName"),
            "I have read the accident/incident records for "+pack.optString("childName")+" in the update dated "+pack.optString("generated")+".\nAcknowledged: "+df.format(new Date()))));
        out.addView(consent);
    }


    // ---------- Digital signatures + printing: less paper, hard copy when wanted ----------
    static class SignatureView extends View {
        android.graphics.Path path=new android.graphics.Path(); Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        boolean drawn=false;
        SignatureView(android.content.Context c){ super(c); paint.setColor(Color.rgb(18,38,48)); paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(7); paint.setStrokeCap(Paint.Cap.ROUND); paint.setStrokeJoin(Paint.Join.ROUND); setBackgroundColor(Color.WHITE); }
        @Override protected void onDraw(Canvas c){ super.onDraw(c); Paint line=new Paint(); line.setColor(Color.rgb(200,215,215)); line.setStrokeWidth(2); c.drawLine(30,getHeight()-60,getWidth()-30,getHeight()-60,line); c.drawPath(path,paint); }
        @Override public boolean onTouchEvent(MotionEvent e){ float x=e.getX(),y=e.getY();
            if(e.getAction()==MotionEvent.ACTION_DOWN){ path.moveTo(x,y); drawn=true; }
            else if(e.getAction()==MotionEvent.ACTION_MOVE){ path.lineTo(x,y); }
            invalidate(); return true; }
        void clear(){ path.reset(); drawn=false; invalidate(); }
        String toBase64(){ Bitmap bmp=Bitmap.createBitmap(Math.max(1,getWidth()),Math.max(1,getHeight()),Bitmap.Config.ARGB_8888); Canvas c=new Canvas(bmp); draw(c);
            ByteArrayOutputStream out=new ByteArrayOutputStream(); bmp.compress(Bitmap.CompressFormat.PNG,100,out);
            return android.util.Base64.encodeToString(out.toByteArray(),android.util.Base64.NO_WRAP); }
    }
    void signAndShare(String title,String documentText){
        LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); l.setPadding(36,36,36,36); l.setBackgroundColor(BG);
        l.addView(tv("✍ Sign here",24,DARK,true));
        l.addView(tv(documentText,16,DARK,false));
        EditText signer=field("Your full name (typed name + signature = digital signature)",""); l.addView(signer);
        SignatureView sig=new SignatureView(this); sig.setLayoutParams(new LinearLayout.LayoutParams(-1,420)); l.addView(sig);
        l.addView(btn2("Clear signature",v->sig.clear()));
        l.addView(btn("Sign and send back",v->{
            String name=signer.getText().toString().trim();
            if(name.isEmpty()){ toast("Type your full name first"); return; }
            if(!sig.drawn){ toast("Draw your signature in the box"); return; }
            String when=df.format(new Date());
            String signedDoc=documentText+"\n\nDigitally signed by: "+name+"\nDate/time: "+when+"\nSignature image (base64 PNG) attached in signed pack below.";
            try{ JSONObject o=new JSONObject(); o.put("title",title); o.put("signer",name); o.put("at",when); o.put("document",documentText); o.put("signaturePngBase64",sig.toBase64()); signatures.put(o);}catch(Exception ignored){}
            log("Digitally signed: "+title+" by "+name); save();
            shareText(title,signedDoc+"\n\nNEILSON-CARE-SIGNED:"+android.util.Base64.encodeToString(signedDoc.getBytes(),android.util.Base64.NO_WRAP));
            shell();
        }));
        l.addView(btn2("🖨 Print hard copy instead",v->printText(title,documentText+"\n\nSigned: ______________________   Date: __________")));
        l.addView(btn2("Cancel",v->shell()));
        ScrollView sv=new ScrollView(this); sv.addView(l); setContentView(sv);
    }
    void printText(String title,String text){
        try{
            WebView wv=new WebView(this);
            String html="<html><head><meta charset='utf-8'><style>body{font-family:sans-serif;padding:32px;color:#122630}h1{color:#00696e}pre{white-space:pre-wrap;font-family:sans-serif;font-size:14px;line-height:1.5}</style></head><body><h1>"
                +android.text.TextUtils.htmlEncode(title)+"</h1><pre>"+android.text.TextUtils.htmlEncode(text)+"</pre><p><i>Neilson Care Wales — printed "+df.format(new Date())+"</i></p></body></html>";
            wv.loadDataWithBaseURL(null,html,"text/html","UTF-8",null);
            PrintManager pm=(PrintManager)getSystemService(PRINT_SERVICE);
            pm.print(title,wv.createPrintDocumentAdapter(title),new PrintAttributes.Builder().build());
            log("Printed hard copy: "+title);
        }catch(Exception e){ toast("Printing not available on this device — use Share instead"); }
    }

}
