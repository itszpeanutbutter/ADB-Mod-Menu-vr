package com.gtaguniversal.modmenu;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.graphics.BitmapFactory;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.*;
import java.io.*;
import java.util.*;
import java.util.zip.ZipInputStream;

/** Archive asset browser: previews image entries and creates a local spawn-request queue. */
public class AssetBrowserActivity extends Activity {
    static final int PICK_ARCHIVE=41;
    LinearLayout root, grid; TextView status; Uri selectedUri;
    ArrayList<String> entries=new ArrayList<>(), queued=new ArrayList<>();
    HashMap<String,Bitmap> thumbs=new HashMap<>();
    int white=Color.WHITE, muted=Color.rgb(180,183,197), purple=Color.rgb(164,115,255);
    @Override public void onCreate(Bundle b){ super.onCreate(b); getWindow().getDecorView().setSystemUiVisibility( View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY );
        root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(20,16,20,16); root.setBackgroundColor(Color.rgb(13,14,20)); setContentView(root);
        TextView title=new TextView(this); title.setText("ASSET BROWSER"); title.setTextColor(white); title.setTextSize(23); title.setTypeface(null,1); root.addView(title);
        TextView explain=new TextView(this); explain.setText("Browse APK/ZIP entries, preview images, and build a local spawn-request list."); explain.setTextColor(muted); explain.setPadding(0,5,0,10); root.addView(explain);
        LinearLayout actions=new LinearLayout(this); root.addView(actions);
        Button pick=new Button(this); pick.setText("SELECT APK / ZIP"); actions.addView(pick,new LinearLayout.LayoutParams(0,54,1)); pick.setOnClickListener(v->pickArchive());
        Button showQueue=new Button(this); showQueue.setText("QUEUE (0)"); actions.addView(showQueue,new LinearLayout.LayoutParams(0,54,1)); showQueue.setOnClickListener(v->displayQueue());
        status=new TextView(this); status.setText("Choose a game archive to scan. Only files readable through Android's file picker can be scanned."); status.setTextColor(purple); status.setPadding(0,12,0,8); root.addView(status);
        ScrollView scroll=new ScrollView(this); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1)); grid=new LinearLayout(this); grid.setOrientation(LinearLayout.VERTICAL); scroll.addView(grid);
    }
    void pickArchive(){ Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT); i.setType("application/*"); i.putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"application/zip","application/vnd.android.package-archive","application/octet-stream"}); i.addCategory(Intent.CATEGORY_OPENABLE); startActivityForResult(i,PICK_ARCHIVE); }
    @Override protected void onActivityResult(int r,int c,Intent data){super.onActivityResult(r,c,data); if(r==PICK_ARCHIVE&&c==RESULT_OK&&data!=null){selectedUri=data.getData(); if(selectedUri!=null){ try{getContentResolver().takePersistableUriPermission(selectedUri,Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception ignored){} scan(selectedUri); }}}
    void scan(Uri uri){ entries.clear(); thumbs.clear(); queued.clear(); grid.removeAllViews(); status.setText("Scanning archive…"); new Thread(()->{
        int count=0; try(InputStream raw=getContentResolver().openInputStream(uri); ZipInputStream zin=new ZipInputStream(new BufferedInputStream(raw))){ java.util.zip.ZipEntry e; while((e=zin.getNextEntry())!=null){ if(e.isDirectory())continue; String name=e.getName(); String low=name.toLowerCase(Locale.ROOT); boolean image=low.endsWith(".png")||low.endsWith(".jpg")||low.endsWith(".jpeg")||low.endsWith(".webp"); boolean asset= image||low.endsWith(".asset")||low.endsWith(".bundle")||low.endsWith(".prefab")||low.endsWith(".mesh")||low.endsWith(".mat")||low.endsWith(".json")||low.endsWith(".txt"); if(!asset)continue;
            entries.add(name); count++; if(image){ ByteArrayOutputStream bytes=new ByteArrayOutputStream(); byte[] buf=new byte[8192]; int n; while((n=zin.read(buf))>0&&bytes.size()<4*1024*1024)bytes.write(buf,0,n); byte[] b=bytes.toByteArray(); Bitmap bm=BitmapFactory.decodeByteArray(b,0,b.length); if(bm!=null)thumbs.put(name,bm); } else { byte[] buf=new byte[4096]; while(zin.read(buf)>0){} } zin.closeEntry(); }
        }catch(Exception ex){ final String msg=ex.getClass().getSimpleName()+": "+ex.getMessage(); runOnUiThread(()->status.setText("Scan error: "+msg)); return; }
        final int found=count; runOnUiThread(()->{ status.setText("Found "+found+" entries (image thumbnails shown when readable). Asset spawning needs a compatible game plugin."); render(entries); });
    }).start(); }
    void render(List<String> list){ grid.removeAllViews(); for(String name:list){ LinearLayout row=new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL); row.setPadding(10,8,10,8); row.setBackground(bg(Color.rgb(28,30,42),14)); LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.setMargins(0,0,0,7); grid.addView(row,lp);
        Bitmap bm=thumbs.get(name); if(bm!=null){ ImageView iv=new ImageView(this); iv.setImageBitmap(bm); iv.setScaleType(ImageView.ScaleType.CENTER_CROP); row.addView(iv,new LinearLayout.LayoutParams(88,88)); }
        TextView label=new TextView(this); label.setText(name); label.setTextColor(white); label.setTextSize(12); label.setPadding(10,4,6,4); row.addView(label,new LinearLayout.LayoutParams(0,-2,1));
        Button q=new Button(this); q.setText(queued.contains(name)?"QUEUED":"ADD"); row.addView(q); q.setOnClickListener(v->{ if(!queued.contains(name))queued.add(name); q.setText("QUEUED"); });
    }}
    void displayQueue(){ grid.removeAllViews(); status.setText("Spawn request queue • "+queued.size()+" items. This is a local list only; it does not spawn objects in a running game."); for(String s:queued){TextView t=new TextView(this); t.setText("• "+s); t.setTextColor(white); t.setPadding(10,12,10,12); grid.addView(t);} Button export=new Button(this); export.setText("SHARE / EXPORT REQUEST LIST"); grid.addView(export); export.setOnClickListener(v->{ StringBuilder sb=new StringBuilder("Spawn request list (not executed):\n"); for(String s:queued)sb.append(s).append("\n"); Intent share=new Intent(Intent.ACTION_SEND); share.setType("text/plain"); share.putExtra(Intent.EXTRA_TEXT,sb.toString()); startActivity(Intent.createChooser(share,"Export request list")); }); Button back=new Button(this); back.setText("BACK TO ASSETS"); grid.addView(back); back.setOnClickListener(v->render(entries)); }
    GradientDrawable bg(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(radius);return d;}
}
