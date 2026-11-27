package com.gtaguniversal.modmenu;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.SharedPreferences;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private final int BG = Color.rgb(13, 14, 20), CARD = Color.rgb(27, 29, 40);
    private final int PURPLE = Color.rgb(157, 105, 255), WHITE = Color.WHITE, MUTED = Color.rgb(164, 166, 184);
    private LinearLayout root, body, nav;
    private SharedPreferences prefs;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        prefs = getSharedPreferences("mods", MODE_PRIVATE);
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(26,20,26,18); root.setBackgroundColor(BG);
        setContentView(root);
        TextView brand = new TextView(this); brand.setText("GTAG  /  UNIVERSAL"); brand.setTextColor(WHITE); brand.setTextSize(23); brand.setTypeface(null, Typeface.BOLD);
        root.addView(brand);
        TextView sub = new TextView(this); sub.setText("QUEST COMPANION  •  v0.1.0"); sub.setTextColor(PURPLE); sub.setTextSize(11); sub.setPadding(0,3,0,16); root.addView(sub);
        body = new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL);
        root.addView(body, new LinearLayout.LayoutParams(-1,0,1));
        nav = new LinearLayout(this); nav.setOrientation(LinearLayout.HORIZONTAL); root.addView(nav);
        button(nav,"HOME",v->showHome(),1); button(nav,"MODS",v->showMods(),1); button(nav,"PAIR",v->showPair(),1); button(nav,"SETTINGS",v->showSettings(),1); button(nav,"ASSETS",v->startActivity(new android.content.Intent(this, AssetBrowserActivity.class)),1);
        showHome();
    }
    private GradientDrawable shape(int color) { GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(18); return d; }
    private TextView text(String s,int size,int color,boolean bold) { TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if(bold)t.setTypeface(null,Typeface.BOLD); return t; }
    private void clear(String title,String desc) {
        body.removeAllViews(); TextView h=text(title,25,WHITE,true); body.addView(h);
        TextView d=text(desc,13,MUTED,false); d.setPadding(0,5,0,16); body.addView(d);
    }
    private void card(String title,String desc) {
        LinearLayout c=new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(17,14,17,14); c.setBackground(shape(CARD));
        TextView h=text(title,16,WHITE,true); c.addView(h); TextView d=text(desc,12,MUTED,false); d.setPadding(0,6,0,0); c.addView(d);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.setMargins(0,0,0,10); body.addView(c,lp);
    }
    private void button(LinearLayout parent,String label,View.OnClickListener click,int weight) {
        Button b=new Button(this); b.setText(label); b.setTextSize(11); b.setTextColor(WHITE); b.setAllCaps(false); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(CARD));
        b.setOnClickListener(click); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,52,weight); p.setMargins(4,5,4,0); parent.addView(b,p);
    }
    private void showHome() {
        clear("Dashboard","A standalone companion app for supported Quest fangames.");
        card("DEVICE","Quest 2  •  Quest 3  •  Quest 3S\nThis app runs separately from the game.");
        card("ADB STATUS","Not paired\nWireless ADB setup is shown in the Pair tab. Pairing is not yet implemented in this starter build.");
        card("MOD LIBRARY","Browse local mod settings and save a configuration. Game effects require a compatible game-side plugin.");
        card("IMPORTANT","A separate app cannot directly change another game's code just by toggling a switch.");
    }
    private void showMods() {
        clear("Mod Library","These are starter configuration switches, not active game cheats. A compatible game plugin must read the exported settings.");
        String[][] groups = {
            {"VISUALS","Custom colour theme","Player highlight (plugin required)","Cosmetic preview (plugin required)"},
            {"MOVEMENT","Movement preset (plugin required)","Comfort vignette (plugin required)"},
            {"UTILITY","Show mod status in companion","Enable debug logging"}
        };
        for(String[] g:groups) {
            TextView title=text(g[0],13,PURPLE,true); title.setPadding(2,5,0,8); body.addView(title);
            for(int i=1;i<g.length;i++) {
                final String key=g[i]; LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL); row.setPadding(14,7,12,7); row.setBackground(shape(CARD));
                TextView label=text(key,14,WHITE,false); row.addView(label,new LinearLayout.LayoutParams(0,48,1));
                Switch sw=new Switch(this); sw.setChecked(prefs.getBoolean(key,false)); sw.setOnCheckedChangeListener((v,on)->prefs.edit().putBoolean(key,on).apply()); row.addView(sw);
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.setMargins(0,0,0,7); body.addView(row,lp);
            }
        }
        Button export=new Button(this); export.setText("SHOW CONFIG SUMMARY"); export.setOnClickListener(v->{
            StringBuilder s=new StringBuilder("Saved configuration:\n");
            for(Map.Entry<String,?> e:prefs.getAll().entrySet()) s.append(e.getKey()).append(" = ").append(e.getValue()).append("\n");
            new android.app.AlertDialog.Builder(this).setTitle("Mod settings").setMessage(s.toString()).setPositiveButton("OK",null).show();
        }); body.addView(export);
    }
    private void showPair() {
        clear("Wireless ADB","Pairing guide for Quest Developer Mode. This starter APK does not perform the ADB pairing handshake yet.");
        card("STEP 1","On the headset, open Settings → System → Developer → Wireless Debugging. Menu names can vary by Quest OS version.");
        card("STEP 2","Choose Pair new device. Keep the six-digit code and pairing address private.");
        card("STEP 3","A real ADB client must perform the secure pairing handshake, then connect to the separate connection address/port. The pairing port and connection port are different.");
        card("CURRENT STATUS","Not connected • No ADB commands are sent by this build.");
    }
    private void showSettings() {
        clear("Settings","Companion app preferences.");
        card("COMPATIBILITY","Quest 2 / Quest 3 / Quest 3S. Game compatibility depends on the specific fangame and its mod-loading support.");
        card("SAFETY","Only install plugins you trust and use mods where the game/community permits them.");
        card("ABOUT","GTAG Universal Mod Menu • starter project • v0.1.0");
    }
}
