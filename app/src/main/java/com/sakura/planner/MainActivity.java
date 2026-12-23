package com.sakura.planner;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.graphics.Typeface;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
  LinearLayout root, list; TextView stats; JSONArray tasks;
  final String PREF="planner", KEY="tasks";
  int pink=0xffc85e8a, ink=0xff49343d;
  public void onCreate(Bundle b){super.onCreate(b); getWindow().setStatusBarColor(0xfffff7fa); getWindow().setNavigationBarColor(0xfffff7fa); getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR); tasks=load(); build(); render(); createChannel();}
  JSONArray load(){try{return new JSONArray(getSharedPreferences(PREF,0).getString(KEY,"[]"));}catch(Exception e){return new JSONArray();}}
  void save(){getSharedPreferences(PREF,0).edit().putString(KEY,tasks.toString()).apply();}
  TextView label(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t;}
  void build(){ScrollView scroll=new ScrollView(this); root=new LinearLayout(this);root.setOrientation(1);root.setPadding(20,24,20,24);root.setBackgroundColor(0xfffff8fb);scroll.addView(root);setContentView(scroll);
    TextView title=label("Sakura Planner 🌸",26,pink);title.setTypeface(null,Typeface.BOLD);root.addView(title);
    root.addView(label("خطط ليومك… وأنجزه خطوة بخطوة",14,ink));
    stats=label("",14,ink);stats.setPadding(0,18,0,18);root.addView(stats);
    Button add=new Button(this);add.setText("＋  إضافة مهمة");add.setTextColor(-1);add.setBackgroundTintList(android.content.res.ColorStateList.valueOf(pink));root.addView(add);add.setOnClickListener(v->addTask());
    list=new LinearLayout(this);list.setOrientation(1);root.addView(list);
  }
  void addTask(){EditText input=new EditText(this);input.setHint("اكتب المهمة");new AlertDialog.Builder(this).setTitle("مهمة جديدة").setView(input).setNegativeButton("إلغاء",null).setPositiveButton("إضافة",(d,w)->{String s=input.getText().toString().trim();if(s.isEmpty())return;try{JSONObject o=new JSONObject();o.put("id",System.currentTimeMillis());o.put("title",s);o.put("done",false);o.put("when",System.currentTimeMillis());tasks.put(o);save();render();}catch(Exception e){}}).show();}
  void render(){list.removeAllViews();int done=0;for(int i=0;i<tasks.length();i++)if(tasks.optJSONObject(i).optBoolean("done"))done++;stats.setText("كل المهام: "+tasks.length()+"     المنجزة: "+done+"     المتبقية: "+(tasks.length()-done));
    for(int i=0;i<tasks.length();i++){final int index=i;JSONObject o=tasks.optJSONObject(i);LinearLayout card=new LinearLayout(this);card.setOrientation(0);card.setGravity(Gravity.CENTER_VERTICAL);card.setPadding(12,12,8,12);card.setBackgroundTintList(null);card.setBackgroundColor(-1);LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.setMargins(0,10,0,0);list.addView(card,cp);
      CheckBox check=new CheckBox(this);check.setButtonTintList(android.content.res.ColorStateList.valueOf(pink));check.setText(o.optString("title"));check.setTextSize(16);check.setTextColor(ink);check.setChecked(o.optBoolean("done"));card.addView(check,new LinearLayout.LayoutParams(0,-2,1));check.setOnCheckedChangeListener((v,c)->{try{o.put("done",c);}catch(Exception e){}save();render();});
      TextView del=label("حذف",13,pink);del.setPadding(12,12,8,12);card.addView(del);del.setOnClickListener(v->{tasks.remove(index);save();render();});
    }
    if(tasks.length()==0){TextView empty=label("لسه مفيش مهام. ابدأ بإضافة أول مهمة ✨",15,ink);empty.setPadding(0,28,0,0);list.addView(empty);}
  }
  void createChannel(){if(android.os.Build.VERSION.SDK_INT>=26){NotificationChannel c=new NotificationChannel("planner","Task reminders",NotificationManager.IMPORTANCE_DEFAULT);((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(c);}}
}
