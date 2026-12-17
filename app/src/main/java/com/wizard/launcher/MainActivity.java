package com.wizard.launcher;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.Bundle;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.util.*;
public class MainActivity extends Activity{
 List<ResolveInfo> apps=new ArrayList<>(); LinearLayout pages,panel;
 Typeface serif=Typeface.create("serif",Typeface.NORMAL);
 protected void onCreate(Bundle b){super.onCreate(b);
  if(!getSharedPreferences("w",0).getBoolean("pass",false))pass();else home();}
 void pass(){EditText e=new EditText(this);e.setInputType(129);e.setTypeface(serif);
  new AlertDialog.Builder(this).setTitle("Enter passcode").setView(e).setCancelable(false)
  .setPositiveButton("OK",(d,w)->{if(e.getText().toString().equals("Wakwabubi")){getSharedPreferences("w",0).edit().putBoolean("pass",true).apply();home();}else pass();}).show();}
 void load(String q){apps.clear();Intent i=new Intent(Intent.ACTION_MAIN);i.addCategory(Intent.CATEGORY_LAUNCHER);
  for(ResolveInfo r:getPackageManager().queryIntentActivities(i,0))
   if(r.loadLabel(getPackageManager()).toString().toLowerCase().contains(q.toLowerCase()))apps.add(r);
  Collections.sort(apps,(a,c)->a.loadLabel(getPackageManager()).toString().compareToIgnoreCase(c.loadLabel(getPackageManager()).toString()));build();}
 void build(){pages.removeAllViews();int W=getResources().getDisplayMetrics().widthPixels;
  for(int p=0;p<Math.max(1,(apps.size()+23)/24);p++){
   ScrollView sv=new ScrollView(this);sv.setLayoutParams(new LinearLayout.LayoutParams(W,-1));
   GridLayout g=new GridLayout(this);g.setColumnCount(4);g.setRowCount(6);
   for(int j=p*24;j<Math.min(apps.size(),(p+1)*24);j++)g.addView(cell(apps.get(j),W/4));
   sv.addView(g);pages.addView(sv);}}
 View cell(ResolveInfo r,int w){LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setGravity(17);l.setPadding(4,10,4,10);
  l.setLayoutParams(new GridLayout.LayoutParams(GridLayout.spec(GridLayout.UNDEFINED),GridLayout.spec(GridLayout.UNDEFINED)));
  l.getLayoutParams().width=w;
  ImageView iv=new ImageView(this);iv.setImageDrawable(r.loadIcon(getPackageManager()));
  iv.setLayoutParams(new LinearLayout.LayoutParams(100,100));l.addView(iv);
  TextView t=new TextView(this);t.setText(r.loadLabel(getPackageManager()));t.setTypeface(serif);t.setTextColor(-1);t.setTextSize(11);t.setGravity(17);t.setMaxLines(1);t.setEllipsize(TextUtils.TruncateAt.END);l.addView(t);
  l.setOnClickListener(v->{Intent i=getPackageManager().getLaunchIntentForPackage(r.activityInfo.packageName);if(i!=null)startActivity(i);});return l;}
 GradientDrawable round(int color,float rad){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(rad);return g;}
 void home(){FrameLayout root=new FrameLayout(this);
  root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xFF0B3D91,0xFF7B2FF7,0xFF00C6FF}));
  LinearLayout main=new LinearLayout(this);main.setOrientation(1);root.addView(main);
  TextClock clock=new TextClock(this);clock.setTypeface(serif);clock.setTextSize(44);clock.setTextColor(-1);clock.setPadding(40,50,0,10);main.addView(clock);
  HorizontalScrollView hs=new HorizontalScrollView(this);hs.setLayoutParams(new LinearLayout.LayoutParams(-1,0,1));
  pages=new LinearLayout(this);hs.addView(pages);main.addView(hs);
  LinearLayout bar=new LinearLayout(this);bar.setGravity(16);bar.setPadding(18,12,18,22);
  EditText search=new EditText(this);search.setTypeface(serif);search.setHint("Search apps");search.setTextColor(-1);search.setHintTextColor(0xFFAEBAC1);
  search.setBackground(round(0xFF1F2C34,70));search.setPadding(45,28,45,28);search.setSingleLine(true);
  search.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
  search.addTextChangedListener(new TextWatcher(){public void afterTextChanged(Editable s){load(s.toString());}public void beforeTextChanged(CharSequence s,int a,int b,int c){}public void onTextChanged(CharSequence s,int a,int b,int c){}});
  bar.addView(search);
  TextView btn=new TextView(this);btn.setText("⌕");btn.setTypeface(serif);btn.setTextSize(26);btn.setTextColor(0xFF111B21);btn.setGravity(17);
  btn.setBackground(round(0xFF00A884,100));btn.setLayoutParams(new LinearLayout.LayoutParams(115,115));
  LinearLayout.LayoutParams bp=(LinearLayout.LayoutParams)btn.getLayoutParams();bp.leftMargin=14;bar.addView(btn);
  main.addView(bar);
  TextView handle=new TextView(this);handle.setText("‹");handle.setTypeface(serif);handle