package com.sakura.planner;

import android.app.*;
import android.appwidget.AppWidgetManager;
import android.content.*;
import android.os.Bundle;
import android.graphics.Typeface;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.util.*;

public class MainActivity extends Activity {
  LinearLayout root,list; TextView stats; JSONArray tasks;
  final String PREF="planner",KEY="tasks"; int pink=0xffc85e8a,ink=0xff49343d;
  public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(0xfffff7fa);getWindow().setNavigationBarColor(0xfffff7fa);getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);tasks=load();build();render();createChannel();if(getIntent().getBooleanExtra("ADD_TASK",false))addTask();}
  JSONArray load(){try{return new JSONArray(getSharedPreferences(PREF,0).getString(KEY,"[]"));}catch(Exception e){return new JSONArray();}}
  void save(){getSharedPreferences(PREF,0).edit().putString(KEY,tasks.toString()).apply();updateWidget();}
  void updateWidget(){AppWidgetManager m=AppWidgetManager.getInstance(this);ComponentName c=new ComponentName(this,PlannerWidgetProvider.class);for(int id:m.getAppWidgetIds(c))PlannerWidgetProvider.update(this,m,id);}
  TextView label(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t;}
  void build(){ScrollView sc=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(20,24,20,24);root.setBackgroundColor(0xfffff8fb);sc.addView(root);setContentView(sc);
    LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);root.addView(header);
    TextView title=label("Planner Reminder",25,pink);title.setTypeface(null,Typeface.BOLD);header.addView(title,new LinearLayout.LayoutParams(0,-2,1));header.addView(label("🌸",25,pink));
    root.addView(label("خطط ليومك… وأنجزه خطوة بخطوة",14,ink));
    stats=label("",14,ink);stats.setPadding(0,18,0,18);root.addView(stats);
    LinearLayout tabs=new LinearLayout(this);tabs.setPadding(0,0,0,12);root.addView(tabs);
    for(String s:new String[]{"اليوم","القادمة","الوارد"}){TextView t=label(s,14,pink);t.setPadding(12,10,12,10);tabs.addView(t);}
    Button add=new Button(this);add.setText("＋  إضافة مهمة");add.setAllCaps(false);add.setTextColor(-1);add.setBackgroundTintList(android.content.res.ColorStateList.valueOf(pink));root.addView(add);add.setOnClickListener(v->addTask());
    list=new LinearLayout(this);list.setOrientation(1);root.addView(list);
  }
  void addTask(){LinearLayout form=new LinearLayout(this);form.setOrientation(1);EditText name=new EditText(this);name.setHint("اسم المهمة");form.addView(name);EditText desc=new EditText(this);desc.setHint("الوصف (اختياري)");form.addView(desc);
    final Calendar due=Calendar.getInstance();final boolean[] remind={false};final int[] priority={1};
    Button date=new Button(this);date.setText("📅  تحديد التاريخ");date.setAllCaps(false);form.addView(date);date.setOnClickListener(v->new DatePickerDialog(this,(p,y,m,d)->{due.set(y,m,d);date.setText("📅  "+d+"/"+(m+1)+"/"+y);},due.get(Calendar.YEAR),due.get(Calendar.MONTH),due.get(Calendar.DAY_OF_MONTH)).show());
    Button time=new Button(this);time.setText("🔔  إضافة تذكير");time.setAllCaps(false);form.addView(time);time.setOnClickListener(v->new TimePickerDialog(this,(p,h,m)->{due.set(Calendar.HOUR_OF_DAY,h);due.set(Calendar.MINUTE,m);due.set(Calendar.SECOND,0);remind[0]=true;time.setText(String.format(Locale.getDefault(),"🔔  %02d:%02d",h,m));},due.get(Calendar.HOUR_OF_DAY),due.get(Calendar.MINUTE),false).show());
    Button pr=new Button(this);pr.setText("⚑  الأولوية: متوسطة");pr.setAllCaps(false);form.addView(pr);pr.setOnClickListener(v->{priority[0]=(priority[0]+1)%3;pr.setText("⚑  الأولوية: "+new String[]{"منخفضة","متوسطة","عالية"}[priority[0]]);});
    new AlertDialog.Builder(this).setTitle("إضافة مهمة").setView(form).setNegativeButton("إلغاء",null).setPositiveButton("إضافة",(d,w)->{String s=name.getText().toString().trim();if(s.isEmpty())return;try{JSONObject o=new JSONObject();o.put("id",System.currentTimeMillis());o.put("title",s);o.put("description",desc.getText().toString());o.put("done",false);o.put("when",due.getTimeInMillis());o.put("priority",priority[0]);o.put("reminder",remind[0]);tasks.put(o);if(remind[0])schedule(o);save();render();}catch(Exception e){}}).show();
  }
  void schedule(JSONObject o){Intent i=new Intent(this,ReminderReceiver.class);i.putExtra("title",o.optString("title"));PendingIntent pi=PendingIntent.getBroadcast(this,(int)o.optLong("id"),i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);AlarmManager a=(AlarmManager)getSystemService(ALARM_SERVICE);if(android.os.Build.VERSION.SDK_INT>=31&&!a.canScheduleExactAlarms())a.set(AlarmManager.RTC_WAKEUP,o.optLong("when"),pi);else a.setExact(AlarmManager.RTC_WAKEUP,o.optLong("when"),pi);}
  void render(){list.removeAllViews();int done=0;for(int i=0;i<tasks.length();i++)if(tasks.optJSONObject(i).optBoolean("done"))done++;stats.setText("كل المهام: "+tasks.length()+"     المنجزة: "+done+"     المتبقية: "+(tasks.length()-done));
    for(int i=0;i<tasks.length();i++){final int n=i;JSONObject o=tasks.optJSONObject(i);LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(10,10,10,10);row.setBackgroundColor(-1);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,10,0,0);list.addView(row,lp);
      CheckBox cb=new CheckBox(this);cb.setText(o.optString("title"));cb.setTextSize(16);cb.setTextColor(ink);cb.setChecked(o.optBoolean("done"));row.addView(cb,new LinearLayout.LayoutParams(0,-2,1));cb.setOnCheckedChangeListener((v,b)->{try{o.put("done",b);}catch(Exception e){}save();render();});
      TextView del=label("حذف",13,pink);row.addView(del);del.setOnClickListener(v->{tasks.remove(n);save();render();});
    }
    if(tasks.length()==0){TextView empty=label("لسه مفيش مهام. ابدأ بإضافة أول مهمة ✨",15,ink);empty.setPadding(0,28,0,0);list.addView(empty);}
  }
  void createChannel(){if(android.os.Build.VERSION.SDK_INT>=26){NotificationChannel c=new NotificationChannel("planner","Task reminders",NotificationManager.IMPORTANCE_DEFAULT);((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(c);}}
}