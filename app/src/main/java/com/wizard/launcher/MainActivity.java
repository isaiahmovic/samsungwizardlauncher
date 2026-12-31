package com.wizard.launcher;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.os.*;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.text.*;
import java.util.*;
public class MainActivity extends Activity {
List<ResolveInfo> apps=new ArrayList<>();
GridLayout grid; Pager pager; TextView clock;
Typeface serif=Typeface.create("serif",Typeface.BOLD);
float dp; int pageW;
Handler handler=new Handler(Looper.getMainLooper());
class Pager extends HorizontalScrollView{
Pager(Context c){super(c);}
public boolean onTouchEvent(MotionEvent e){
boolean r=super.onTouchEvent(e);
if(e.getAction()==MotionEvent.ACTION_UP||e.getAction()==MotionEvent.ACTION_CANCEL){
int page=Math.round((float)getScrollX()/pageW);
postDelayed(()->smoothScrollTo(page*pageW,0),50);}
return r;}}
protected void onCreate(Bundle b){
super.onCreate(b);
dp=getResources().getDisplayMetrics().density;
pageW=getResources().getDisplayMetrics().widthPixels;
getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER);
getWindow().setBackgroundDrawableResource(android.R.color.transparent);
if(getSharedPreferences("w",0).getBoolean("pass",false))buildUI();else pass();}
protected void onNewIntent(Intent i){super.onNewIntent(i);goHome();}
public void onBackPressed(){goHome();}
void goHome(){if(pager!=null)pager.smoothScrollTo(0,0);}
void goApps(){if(pager!=null)pager.smoothScrollTo(pageW,0);}
void pass(){
EditText e=new EditText(this);
e.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
new AlertDialog.Builder(this).setTitle("Enter passcode").setView(e).setCancelable(false)
.setPositiveButton("OK",(d,w)->{
if(e.getText().toString().equals("Wakwabubi")){
getSharedPreferences("w",0).edit().putBoolean("pass",true).apply();buildUI();
}else pass();}).show();}
TextView banner(float size){
TextView t=new TextView(this);
t.setText("THIS PC BELONGS TO ISAIAH MOVIC\nSIMPLE WIZARD");
t.setTextColor(Color.WHITE);t.setTextSize(size);t.setTypeface(serif);
t.setGravity(Gravity.CENTER);t.setShadowLayer(6,0,2,Color.BLACK);
return t;}