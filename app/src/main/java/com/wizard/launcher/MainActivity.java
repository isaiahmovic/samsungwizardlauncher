package com.wizard.launcher;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.os.*;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    List<ResolveInfo> apps = new ArrayList<>();
    GridLayout grid;
    Typeface serif = Typeface.create("serif", Typeface.BOLD);
    float dp;

    protected void onCreate(Bundle b) {
        super.onCreate(b);
        dp = getResources().getDisplayMetrics().density;
        if (getSharedPreferences("w",0).getBoolean("pass",false)) home();
        else pass();
    }

    void pass() {
        EditText e = new EditText(this);
        e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        new AlertDialog.Builder(this).setTitle("Enter passcode").setView(e).setCancelable(false)
        .setPositiveButton("OK",(d,w)->{
            if (e.getText().toString().equals("Wakwabubi")) {
                getSharedPreferences("w",0).edit().putBoolean("pass",true).apply();
                home();
            } else pass();
        }).show();
    }

    void home() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding((int)(16*dp),(int)(40*dp),(int)(16*dp),(int)(16*dp));
        root.setBackgroundColor(Color.BLACK);

        TextView title = new TextView(this);
        title.setText("𝔗 𝐓𝐇𝐈𝐒 𝐏𝐂 𝐁𝐄𝐋𝐎𝐍𝐆𝐒 𝐓𝐎 𝐈𝐒𝐀𝐈𝐀𝐇 𝐌𝐎𝐕𝐈𝐂 𝔖\n𝐒𝐈𝐌𝐏𝐋𝐄 𝐖𝐈𝐙𝐀𝐑𝐃 𝔍");
        title.setTextColor(Color.WHITE);
        title.setTextSize(17);
        title.setTypeface(serif);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        EditText search = new EditText(this);
        search.setHint("Search apps");
        search.setTextColor(Color.WHITE);
        search.setHintTextColor(Color.GRAY);
        root.addView(search);

        ScrollView sv = new ScrollView(this);
        grid = new GridLayout(this);
        sv.addView(grid);
        root.addView(sv, new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root);

        search.addTextChangedListener(new TextWatcher(){
            public void afterTextChanged(Editable s){ load(s.toString()); }
            public void beforeTextChanged(CharSequence s,int a,int b,int c){}
            public void onTextChanged(CharSequence s,int a,int b,int c){}
        });
        load("");
    }

    void load(String q) {
        apps.clear();
        Intent i = new Intent(Intent.ACTION_MAIN);
        i.addCategory(Intent.CATEGORY_LAUNCHER);
        for (ResolveInfo r : getPackageManager().queryIntentActivities(i,0))
            if (r.loadLabel(getPackageManager()).toString().toLowerCase().contains(q.toLowerCase()))
                apps.add(r);
        Collections.sort(apps,(a,c)->a.loadLabel(getPackageManager()).toString()
            .compareToIgnoreCase(c.loadLabel(getPackageManager()).toString()));
        build();
    }

    void build() {
        grid.removeAllViews();
        int widthDp = (int)(getResources().getDisplayMetrics().widthPixels/dp);
        int cols = Math.max(4, widthDp/90);
        int cellW = getResources().getDisplayMetrics().widthPixels/cols;
        grid.setColumnCount(cols);
        for (ResolveInfo r : apps) grid.addView(cell(r,cellW));
    }

    View cell(ResolveInfo r,int w) {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER);
        l.setPadding(4,(int)(10*dp),4,(int)(10*dp));
        GridLayout.LayoutParams p = new GridLayout.LayoutParams();
        p.width = w;
        l.setLayoutParams(p);

        ImageView iv = new ImageView(this);
        iv.setImageDrawable(r.loadIcon(getPackageManager()));
        int icon = (int)(56*dp);
        iv.setLayoutParams(new LinearLayout.LayoutParams(icon,icon));
        l.addView(iv);

        TextView t = new TextView(this);
        t.setText(fancy(r.loadLabel(getPackageManager()).toString()));
        t.setTypeface(serif);
        t.setTextColor(Color.WHITE);
        t.setTextSize(11);
        t.setGravity(Gravity.CENTER);
        t.setMaxLines(1);
        t.setEllipsize(TextUtils.TruncateAt.END);
        l.addView(t);

        l.setOnClickListener(v->{
            Intent i = getPackageManager().getLaunchIntentForPackage(r.activityInfo.packageName);
            if (i != null) startActivity(i);
        });
        return l;
    }

    String fancy(String s) {
        String up = "𝐀𝐁𝐂𝐃𝐄𝐅𝐆𝐇𝐈𝐉𝐊𝐋𝐌𝐍𝐎𝐏𝐐𝐑𝐒𝐓𝐔𝐕𝐖𝐗𝐘𝐙";
        String low = "𝐚𝐛𝐜𝐝𝐞𝐟𝐠𝐡𝐢𝐣𝐤𝐥𝐦𝐧𝐨𝐩𝐪𝐫𝐬𝐭𝐮𝐯𝐰𝐱𝐲𝐳";
        StringBuilder o = new StringBuilder();
        for (char c : s.toCharArray()) {
            if (c>='A' && c<='Z') o.append(up.substring((c-'A')*2,(c-'A')*2+2));
            else if (c>='a' && c<='z') o.append(low.substring((c-'a')*2,(c-'a')*2+2));
            else o.append(c);
        }
        return o.toString();
    }
}