package com.myanmar.timbermanager;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.database.Cursor;
import android.database.sqlite.*;
import android.graphics.Typeface;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    DB db;
    LinearLayout root, body;
    EditText thick, width, length, qty, price, tonQty, tonPrice;
    Spinner species, mode, action;
    TextView result;
    String lastCsv = "";
    final String[] woods = {"ကျွန်းသစ်","ပိတောက်သစ်","ပျဉ်းကတိုးသစ်","အင်ကြင်းသစ်","အခြားသစ်"};
    final String[] modes = {"CFT (ကုဗပေ)","တန် (Ton)"};
    final String[] actions = {"အဝယ်","အရောင်း"};

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        db = new DB(this);
        showHome();
    }
    int dp(int n){ return (int)(n*getResources().getDisplayMetrics().density); }
    TextView text(String s,int size, boolean bold){
        TextView t=new TextView(this); t.setText(s); t.setTextSize(size);
        t.setTextColor(0xff18352b); if(bold)t.setTypeface(null, Typeface.BOLD);
        t.setPadding(0,dp(7),0,dp(7)); return t;
    }
    Button btn(String s, Runnable r){
        Button b=new Button(this); b.setText(s); b.setAllCaps(false);
        b.setOnClickListener(v->r.run()); return b;
    }
    EditText edit(String hint,String val){
        EditText e=new EditText(this); e.setSingleLine(true); e.setText(val);
        e.setHint(hint); e.setTextSize(16); e.setInputType(8194);
        return e;
    }
    void init(String title){
        root=new LinearLayout(this); root.setOrientation(1); root.setBackgroundColor(0xfff5f7f5);
        TextView head=text("🌳  MYANMAR TIMBER MANAGER\n"+title,20,true);
        head.setTextColor(-1); head.setBackgroundColor(0xff173f32); head.setPadding(dp(16),dp(18),dp(16),dp(18));
        root.addView(head);
        ScrollView sc=new ScrollView(this); body=new LinearLayout(this); body.setOrientation(1);
        body.setPadding(dp(16),dp(10),dp(16),dp(20)); sc.addView(body); root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout nav=new LinearLayout(this); nav.setBackgroundColor(0xffe4eee7);
        nav.addView(btn("ပင်မ",()->showHome()),new LinearLayout.LayoutParams(0,dp(54),1));
        nav.addView(btn("စာရင်းသွင်း",()->showForm()),new LinearLayout.LayoutParams(0,dp(54),1));
        nav.addView(btn("မှတ်တမ်း",()->showRecords()),new LinearLayout.LayoutParams(0,dp(54),1));
        nav.addView(btn("လက်ကျန်",()->showStock()),new LinearLayout.LayoutParams(0,dp(54),1));
        root.addView(nav); setContentView(root);
    }
    void showHome(){
        init("သစ်လုပ်ငန်း စီမံခန့်ခွဲမှု");
        body.addView(text("လုပ်ငန်းအနှစ်ချုပ်",19,true));
        double buy=db.sum("အဝယ်"), sell=db.sum("အရောင်း");
        double buyC=db.volume("အဝယ်","CFT"), sellC=db.volume("အရောင်း","CFT");
        body.addView(text("စုစုပေါင်း အဝယ်  : "+fmt(buy)+" ကျပ်",17,true));
        body.addView(text("စုစုပေါင်း အရောင်း : "+fmt(sell)+" ကျပ်",17,true));
        body.addView(text("CFT လက်ကျန် : "+String.format(Locale.US,"%.3f",buyC-sellC),17,true));
        body.addView(text("စာရင်းအရ အမြတ်/အရှုံး : "+fmt(sell-buy)+" ကျပ်",17,true));
        body.addView(text("မှတ်ချက် - ဤအမြတ်/အရှုံးသည် စုစုပေါင်းအဝယ်နှင့် အရောင်းကွာခြားချက်သာဖြစ်ပြီး ကုန်ကျစရိတ်၊ လက်ကျန်တန်ဖိုး မပါဝင်သေးပါ။",13,false));
        body.addView(btn("＋ သစ်အဝယ် / အရောင်း စာရင်းသွင်းရန်",()->showForm()));
        body.addView(btn("စာရင်းကို CSV (Excel ဖွင့်နိုင်) ထုတ်ရန်",()->exportCsv()));
    }
    void showForm(){
        init("အဝယ် / အရောင်း စာရင်းသွင်း");
        body.addView(text("အရောင်းအဝယ်အမျိုးအစား",16,true));
        action=new Spinner(this); action.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,actions)); body.addView(action);
        body.addView(text("သစ်အမျိုးအစား",16,true));
        species=new Spinner(this); species.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,woods)); body.addView(species);
        body.addView(text("တွက်ချက်နည်း",16,true));
        mode=new Spinner(this); mode.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,modes)); body.addView(mode);
        body.addView(text("CFT အတွက် အရွယ်အစား (လက်မ / ပေ)",16,true));
        thick=edit("အထူ (လက်မ)","2"); width=edit("အနံ (လက်မ)","6"); length=edit("အလျား (ပေ)","10"); qty=edit("အရေအတွက် (ချောင်း)","1");
        addField("အထူ (လက်မ)",thick); addField("အနံ (လက်မ)",width); addField("အလျား (ပေ)",length); addField("အရေအတွက် (ချောင်း)",qty);
        body.addView(text("တန်တွက်ရန်",16,true));
        tonQty=edit("တန် အရေအတွက်","1"); tonPrice=edit("တစ်တန်ဈေး (ကျပ်)","5000000");
        addField("တန် အရေအတွက်",tonQty); addField("တစ်တန်ဈေး (ကျပ်)",tonPrice);
        price=edit("တစ် CFT ဈေး (ကျပ်)","50000"); addField("တစ် CFT ဈေး (ကျပ်)",price);
        result=text("တွက်ချက်ရလဒ်ကို ဤနေရာတွင် ပြပါမည်။",16,true); body.addView(result);
        body.addView(btn("တွက်ချက်ရန်",()->calculate()));
        body.addView(btn("စာရင်းသိမ်းရန်",()->save()));
    }
    void addField(String label,EditText e){ body.addView(text(label,14,true)); body.addView(e); }
    double val(EditText e){ try{return Double.parseDouble(e.getText().toString().trim());}catch(Exception x){return 0;} }
    double cft(){ return val(thick)*val(width)*val(length)*val(qty)/144.0; }
    void calculate(){
        if(mode.getSelectedItemPosition()==0){
            double v=cft(); result.setText(String.format(Locale.US,"စုစုပေါင်း %.3f CFT\nကျသင့်ငွေ %s ကျပ်",v,fmt(v*val(price))));
        } else {
            result.setText(String.format(Locale.US,"တန် %.3f Ton\nကျသင့်ငွေ %s ကျပ်",val(tonQty),fmt(val(tonQty)*val(tonPrice))));
        }
    }
    void save(){
        String a=actions[action.getSelectedItemPosition()], sp=woods[species.getSelectedItemPosition()];
        boolean isC=mode.getSelectedItemPosition()==0;
        double volume=isC?cft():val(tonQty), rate=isC?val(price):val(tonPrice);
        double total=volume*rate;
        if(volume<=0 || rate<=0){ new AlertDialog.Builder(this).setMessage("အရေအတွက်နှင့် ဈေးနှုန်းကို မှန်ကန်စွာ ထည့်ပါ။").setPositiveButton("OK",null).show(); return; }
        db.insert(a,sp,isC?"CFT":"Ton",volume,rate,total);
        new AlertDialog.Builder(this).setMessage("စာရင်းကို ဖုန်းထဲတွင် သိမ်းဆည်းပြီးပါပြီ။\n"+fmt(total)+" ကျပ်").setPositiveButton("OK",(d,w)->showRecords()).show();
    }
    void showRecords(){
        init("အဝယ် / အရောင်း မှတ်တမ်း");
        Cursor c=db.getReadableDatabase().rawQuery("SELECT * FROM entries ORDER BY id DESC",null);
        if(c.getCount()==0) body.addView(text("မှတ်တမ်း မရှိသေးပါ။",17,true));
        while(c.moveToNext()){
            String s=c.getString(1)+" | "+c.getString(2)+" | "+c.getString(3);
            body.addView(text(s,15,true));
            body.addView(text(String.format(Locale.US,"ပမာဏ %.3f %s × ဈေး %s = %s ကျပ်",c.getDouble(4),c.getString(3),fmt(c.getDouble(5)),fmt(c.getDouble(6))),14,false));
            body.addView(text(c.getString(7),12,false));
            View line=new View(this); line.setBackgroundColor(0xffd5ded8); body.addView(line,new LinearLayout.LayoutParams(-1,dp(1)));
        } c.close();
        body.addView(btn("CSV (Excel) ထုတ်ရန်",()->exportCsv()));
    }
    void showStock(){
        init("သစ်လက်ကျန်");
        body.addView(text("သစ်အမျိုးအစားအလိုက် CFT လက်ကျန်",18,true));
        for(String w:woods){
            double v=db.woodVolume(w,"အဝယ်","CFT")-db.woodVolume(w,"အရောင်း","CFT");
            body.addView(text(w+" : "+String.format(Locale.US,"%.3f CFT",v),16,true));
        }
        body.addView(text("တန် လက်ကျန်",18,true));
        for(String w:woods){
            double v=db.woodVolume(w,"အဝယ်","Ton")-db.woodVolume(w,"အရောင်း","Ton");
            body.addView(text(w+" : "+String.format(Locale.US,"%.3f Ton",v),16,true));
        }
        body.addView(text("သတိပြုရန် - CFT နှင့် တန်ကို သီးခြားစာရင်းထားသည်။ တစ်တန် = CFT သတ်မှတ်နှုန်းကို သစ်အမျိုးအစားအလိုက် စစ်ဆေးသတ်မှတ်ပါ။",13,false));
    }
    String fmt(double n){ return String.format(Locale.US,"%,.0f",n); }
    void exportCsv(){
        StringBuilder b=new StringBuilder("အမျိုးအစား,သစ်အမျိုးအစား,ယူနစ်,ပမာဏ,တစ်ယူနစ်ဈေး,စုစုပေါင်း,ရက်စွဲ\n");
        Cursor c=db.getReadableDatabase().rawQuery("SELECT * FROM entries ORDER BY id",null);
        while(c.moveToNext()) b.append(c.getString(1)).append(",").append(c.getString(2)).append(",").append(c.getString(3)).append(",").append(c.getDouble(4)).append(",").append(c.getDouble(5)).append(",").append(c.getDouble(6)).append(",").append(c.getString(7)).append("\n");
        c.close(); lastCsv=b.toString();
        Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT); i.setType("text/csv"); i.putExtra(Intent.EXTRA_TITLE,"Myanmar_Timber_Records.csv"); startActivityForResult(i,42);
    }
    @Override protected void onActivityResult(int r,int s,Intent d){
        super.onActivityResult(r,s,d);
        if(r==42 && s==RESULT_OK && d!=null){ try{
            java.io.OutputStream o=getContentResolver().openOutputStream(d.getData());
            o.write(("\ufeff"+lastCsv).getBytes("UTF-8")); o.close();
            Toast.makeText(this,"CSV ဖိုင် သိမ်းပြီးပါပြီ။",Toast.LENGTH_LONG).show();
        }catch(Exception e){Toast.makeText(this,"ဖိုင်သိမ်းမရပါ။",Toast.LENGTH_LONG).show();}}
    }
    static class DB extends SQLiteOpenHelper{
        DB(Context c){super(c,"timber_local.db",null,1);}
        public void onCreate(SQLiteDatabase d){d.execSQL("CREATE TABLE entries(id INTEGER PRIMARY KEY AUTOINCREMENT, action TEXT, species TEXT, unit TEXT, volume REAL, rate REAL, total REAL, date TEXT)");}
        public void onUpgrade(SQLiteDatabase d,int a,int b){}
        void insert(String a,String s,String u,double v,double r,double t){
            ContentValues x=new ContentValues(); x.put("action",a);x.put("species",s);x.put("unit",u);x.put("volume",v);x.put("rate",r);x.put("total",t);
            x.put("date",new SimpleDateFormat("yyyy-MM-dd HH:mm",Locale.US).format(new Date())); getWritableDatabase().insert("entries",null,x);
        }
        double sum(String a){Cursor c=getReadableDatabase().rawQuery("SELECT COALESCE(SUM(total),0) FROM entries WHERE action=?",new String[]{a});c.moveToFirst();double v=c.getDouble(0);c.close();return v;}
        double volume(String a,String u){Cursor c=getReadableDatabase().rawQuery("SELECT COALESCE(SUM(volume),0) FROM entries WHERE action=? AND unit=?",new String[]{a,u});c.moveToFirst();double v=c.getDouble(0);c.close();return v;}
        double woodVolume(String w,String a,String u){Cursor c=getReadableDatabase().rawQuery("SELECT COALESCE(SUM(volume),0) FROM entries WHERE species=? AND action=? AND unit=?",new String[]{w,a,u});c.moveToFirst();double v=c.getDouble(0);c.close();return v;}
    }
}
