package com.wizard.launcher;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.os.Bundle;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.util.*;
public class MainActivity extends Activity{
 List<ResolveInfo> apps=new ArrayList<>(); LinearLayout pages,panel;
 protected void onCreate(Bundle b){super.onCreate(b);
  if(!getSharedPreferences("w",0).getBoolean("pass",false))pass();else home();}
 void pass(){EditText e=new EditText(this);e.setInputType(129);
  new AlertDialog.Builder(this).setTitle("Enter passcode").setView(e).setCancelable(false)
  .setPositiveButton("OK",(d,w)->{if(e.getText().toString().equals("Wakwabubi")){getSharedPreferences("w",0).edit().putBoolean("pass",true).apply();home();}else pass();}).show();}
 void load(String q){apps.clear();Intent i=new Intent(Intent.ACTION_MAIN);i.addCategory(Intent.CATEGORY_LAUNCHER);
  for(ResolveInfo r:getPackageManager().queryIntentActivities(i,0))
   if(r.loadLabel(getPackageManager()).toString().toLowerCase().contains(q.toLowerCase()))apps.add(r);
  Collections.sort(apps,(a,c)->a.loadLabel(getPackageManager()).toString().compareToIgnoreCase(c.loadLabel(getPackageManager()).toString()));build();}
 void build(){pages.removeAllViews();
  for(int p=0;p<Math.max(1,(apps.size()+23)/24);p++){
   GridLayout g=new GridLayout(this);g.setColumnCount(4);g.setRowCount(6);
   g.setLayoutParams(new LinearLayout.LayoutParams(getResources().getDisplayMetrics().widthPixels,-1));
   for(int j=p*24;j<Math.min(apps.size(),(p+1)*24);j++)g.addView(cell(apps.get(j)));
   pages.addView(g);}}
 View cell(ResolveInfo r){LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setGravity(17);l.setPadding(4,10,4,10);
  l.setLayoutParams(new GridLayout.LayoutParams(GridLayout.spec(GridLayout.UNDEFINED,1f),GridLayout.spec(GridLayout.UNDEFINED,1f)));
  ImageView iv=new ImageView(this);iv.setImageDrawable(r.loadIcon(getPackageManager()));
  iv.setLayoutParams(new LinearLayout.LayoutParams(110,110));l.addView(iv);
  TextView t=new TextView(this);t.setText(r.loadLabel(getPackageManager()));t.setTextColor(-1);t.setTextSize(11);t.setGravity(17);t.setMaxLines(1);l.addView(t);
  l.setOnClickListener(v->{Intent i=getPackageManager().getLaunchIntentForPackage(r.activityInfo.packageName);if(i!=null)startActivity(i);});return l;}
 void home(){FrameLayout root=new FrameLayout(this);
  root.setBackground(new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TL_BR,new int[]{0xFF0B3D91,0xFF7B2FF7,0xFF00C6FF}));
  LinearLayout main=new LinearLayout(this);main.setOrientation(1);root.addView(main);
  TextClock clock=new TextClock(this);clock.setTextSize(44);clock.setTextColor(-1);clock.setPadding(40,50,0,10);main.addView(clock);
  HorizontalScrollView hs=new HorizontalScrollView(this);hs.setLayoutParams(new LinearLayout.LayoutParams(-1,0,1));
  pages=new LinearLayout(this);hs.addView(pages);main.addView(hs);
  EditText search=new EditText(this);search.setHint("Search apps");search.setTextColor(-1);search.setHintTextColor(0xFFDDDDDD);
  search.setBackgroundColor(0x55000000);search.setPadding(35,25,35,25);
  search.addTextChangedListener(new TextWatcher(){public void afterTextChanged(Editable s){load(s.toString());}public void beforeTextChanged(CharSequence s,int a,int b,int c){}public void onTextChanged(CharSequence s,int a,int b,int c){}});
  main.addView(search);
  TextView handle=new TextView(this);handle.setText("‹");handle.setTextSize(28);handle.setTextColor(-1);handle.setBackgroundColor(0x66000000);handle.setPadding(12,60,12,60);
  root.addView(handle,new FrameLayout.LayoutParams(-2,-2,5|16));
  panel=new LinearLayout(this);panel.setOrientation(1);panel.setBackgroundColor(0xEE111827);panel.setPadding(20,40,20,40);panel.setVisibility(8);
  String[] fav={"com.whatsapp","com.algoriddim.djay","com.github.android","com.winlator","com.sec.android.app.camera","com.android.settings"};
  for(String pkg:fav){try{ImageView iv=new ImageView(this);iv.setImageDrawable(getPackageManager().getApplicationIcon(pkg));
   iv.setLayoutParams(new LinearLayout.LayoutParams(120,120));iv.setPadding(0,18,0,18);
   iv.setOnClickListener(v->{Intent i=getPackageManager().getLaunchIntentForPackage(pkg);if(i!=null)startActivity(i);});panel.addView(iv);}catch(Exception ignored){}}
  root.addView(panel,new FrameLayout.LayoutParams(-2,-1,5));
  handle.setOnClickListener(v->panel.setVisibility(panel.getVisibility()==0?8:0));
  setContentView(root);load("");}
}