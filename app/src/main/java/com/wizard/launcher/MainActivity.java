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
    List<ResolveInfo> apps = new ArrayList<>();
    GridLayout grid;
    Pager pager;
    TextView clock;
    Typeface serif = Typeface.create("serif", Typeface.BOLD);
    float dp;
    int pageW;
    Handler handler = new Handler();

    class Pager extends HorizontalScrollView {
        Pager(Context c){ super(c); }
        public boolean onTouchEvent(MotionEvent e){
            boolean r = super.onTouchEvent(e);
            if(e.getAction()==MotionEvent.ACTION_UP || e.getAction()==MotionEvent.ACTION_CANCEL){
                int page = Math.round((float)getScrollX()/pageW);
                postDelayed(()->smoothScrollTo(page*pageW,0),50);
            }
            return r;
        }
    }

    protected void onCreate(Bundle b){
        super.onCreate(b);
        dp = getResources().getDisplayMetrics().density;
        pageW = getResources().getDisplayMetrics().widthPixels;
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER);
        getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        if(getSharedPreferences("w",0).getBoolean("pass",false)) buildUI();
        else pass();
    }

    protected void onNewIntent(Intent i){ super.onNewIntent(i); goHome(); }
    public void onBackPressed(){ goHome(); }
    void goHome(){ if(pager!=null) pager.smoothScrollTo(0,0); }
    void goApps(){ if(pager!=null) pager.smoothScrollTo(pageW,0); }

    void pass(){
        EditText e = new EditText(this);
        e.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
        new AlertDialog.Builder(this).setTitle("Enter passcode").setView(e).setCancelable(false)
        .setPositiveButton("OK",(d,w)->{
            if(e.getText().toString().equals("Wakwabubi")){
                getSharedPreferences("w",0).edit().putBoolean("pass",true).apply();
                buildUI();
            } else pass();
        }).show();
    }

    TextView banner(float size){
        TextView t = new TextView(this);
        t.setText("𝔗 𝐓𝐇𝐈𝐒 𝐏𝐂 𝐁𝐄𝐋𝐎𝐍𝐆𝐒 𝐓𝐎 𝐈𝐒𝐀𝐈𝐀𝐇 𝐌𝐎𝐕𝐈𝐂 𝔖\n𝐒𝐈𝐌𝐏𝐋𝐄 𝐖𝐈𝐙𝐀𝐑𝐃 𝔍");
        t.setTextColor(Color.WHITE);
        t.setTextSize(size);
        t.setTypeface(serif);
        t.setGravity(Gravity.CENTER);
        t.setShadowLayer(6,0,2,Color.BLACK);
        return t;
    }

    LinearLayout page(int bg){
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setBackgroundColor(bg);
        l.setPadding((int)(16*dp),(int)(40*dp),(int)(16*dp),(int)(20*dp));
        l.setLayoutParams(new LinearLayout.LayoutParams(pageW,-1));
        return l;
    }

    void buildUI(){
        pager = new Pager(this);
        pager.setHorizontalScrollBarEnabled(false);
        pager.setFillViewport(true);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);

        LinearLayout home = page(Color.TRANSPARENT);
        home.addView(banner(17));

        clock = new TextView(this);
        clock.setTextColor(Color.WHITE);
        clock.setTextSize(42);
        clock.setTypeface(serif);
        clock.setGravity(Gravity.CENTER);
        clock.setShadowLayer(6,0,2,Color.BLACK);
        home.addView(clock);
        tick();

        home.addView(new View(this), new LinearLayout.LayoutParams(-1,0,1));

        TextView hint = new TextView(this);
        hint.setText("︿ Swipe up or left for apps");
        hint.setTextColor(Color.WHITE);
        hint.setTypeface(serif);
        hint.setGravity(Gravity.CENTER);
        hint.setShadowLayer(6,0,2,Color.BLACK);
        hint.setPadding(0,(int)(20*dp),0,(int)(20*dp));
        hint.setOnClickListener(v->goApps());
        home.addView(hint);

        LinearLayout dock = new LinearLayout(this);
        dock.setGravity(Gravity.CENTER);
        dock.addView(dockBtn(new Intent(Intent.ACTION_DIAL)));
        dock.addView(dockBtn(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MESSAGING)));
        dock.addView(dockBtn(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.google.com"))));
        dock.addView(dockBtn(new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE)));
        home.addView(dock);

        final float[] sy={0};
        home.setOnTouchListener((v,ev)->{
            if(ev.getAction()==MotionEvent.ACTION_DOWN) sy[0]=ev.getY();
            if(ev.getAction()==MotionEvent.ACTION_UP && sy[0]-ev.getY()>80) goApps();
            return false;
        });

        LinearLayout drawer = page(Color.argb(150,0,0,0));
        drawer.addView(banner(14));

        EditText search = new EditText(this);
        search.setHint("Search apps");
        search.setTextColor(Color.WHITE);
        search.setHintTextColor(Color.LTGRAY);
        search.setTypeface(serif);
        drawer.addView(search);

        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        grid = new GridLayout(this);
        sv.addView(grid, new ScrollView.LayoutParams(-1,-2));
        drawer.addView(sv, new LinearLayout.LayoutParams(-1,0,1));

        search.addTextChangedListener(new TextWatcher(){
            public void afterTextChanged(Editable s){ load(s.toString()); }
            public void beforeTextChanged(CharSequence s,int a,int b,int c){}
            public void onTextChanged(CharSequence s,int a,int b,int c){}
        });

        row.addView(home);
        row.addView(drawer);
        pager.addView(row);
        setContentView(pager);
        load("");
    }

    void tick(){
        if(clock!=null) clock.setText(new SimpleDateFormat("HH:mm\nEEE, d MMM",Locale.ENGLISH).format(new Date()));
        handler.postDelayed(this::tick,30000);
    }

    View dockBtn(Intent intent){
        ImageView iv = new ImageView(this);
        ResolveInfo r = getPackageManager().resolveActivity(intent,0);
        if(r!=null) iv.setImageDrawable(r.loadIcon(getPackageManager()));
        int s=(int)(56*dp);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(s,s);
        p.setMargins((int)(12*dp),0,(int)(12*dp),0);
        iv.setLayoutParams(p);
        iv.setOnClickListener(v->{ try{startActivity(intent);}catch(Exception ignored){} });
        return iv;
    }

    void load(String q){
        apps.clear();
        Intent i=new Intent(Intent.ACTION_MAIN);
        i.addCategory(Intent.CATEGORY_LAUNCHER);
        for(ResolveInfo r:getPackageManager().queryIntentActivities(i,0))
            if(r.loadLabel(getPackageManager()).toString().toLowerCase().contains(q.toLowerCase())) apps.add(r);
        Collections.sort(apps,(a,c)->a.loadLabel(getPackageManager()).toString()
            .compareToIgnoreCase(c.loadLabel(getPackageManager()).toString()));
        build();
    }

    void build(){
        grid.removeAllViews();
        int cols=4;
        int cellW=(pageW-(int)(32*dp))/cols;
        grid.setColumnCount(cols);
        for(ResolveInfo r:apps) grid.addView(cell(r,cellW));
    }

    View cell(ResolveInfo r,int w){
        LinearLayout l=new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER);
        l.setPadding(4,(int)(10*dp),4,(int)(10*dp));
        GridLayout.LayoutParams p=new GridLayout.LayoutParams();
        p.width=w;
        l.setLayoutParams(p);

        ImageView iv=new ImageView(this);
        iv.setImageDrawable(r.loadIcon(getPackageManager()));
        int icon=(int)(56*dp);
        iv.setLayoutParams(new LinearLayout.LayoutParams(icon,icon));
        l.addView(iv);

        TextView t=new TextView(this);
        t.setText(fancy(r.loadLabel(getPackageManager()).toString()));
        t.setTypeface(serif);
        t.setTextColor(Color.WHITE);
        t.setTextSize(11);
        t.setGravity(Gravity.CENTER);
        t.setMaxLines(1);
        t.setEllipsize(TextUtils.TruncateAt.END);
        l.addView(t);

        l.setOnClickListener(v->{
            Intent i=getPackageManager().getLaunchIntentForPackage(r.activityInfo.packageName);
            if(i!=null) startActivity(i);
        });
        return l;
    }

    String fancy(String s){
        StringBuilder o=new StringBuilder();
        for(char c:s.toCharArray()){
            if(c>='A'&&c<='Z') o.appendCodePoint(0x1D400+c-'A');
            else if(c>='a'&&c<='z') o.appendCodePoint(0x1D41A+c-'a');
            else o.append(c);
        }
        return o.toString();
    }
}