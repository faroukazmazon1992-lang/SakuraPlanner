package com.sakura.planner;
import android.appwidget.*;import android.content.*;import android.widget.*;import android.app.*;import android.os.*;import org.json.*;import java.util.*;
public class PlannerWidgetProvider extends AppWidgetProvider {
 public void onUpdate(Context c,AppWidgetManager m,int[] ids){for(int id:ids)update(c,m,id);}
 public static void update(Context c,AppWidgetManager m,int id){
  RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.planner_widget);
  try{JSONArray a=new JSONArray(c.getSharedPreferences("planner",0).getString("tasks","[]"));int total=a.length(),done=0,count=0;StringBuilder b=new StringBuilder();Calendar today=Calendar.getInstance();
   for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o.optBoolean("done")){done++;continue;}long when=o.optLong("when",System.currentTimeMillis());Calendar d=Calendar.getInstance();d.setTimeInMillis(when);if(d.get(Calendar.YEAR)==today.get(Calendar.YEAR)&&d.get(Calendar.DAY_OF_YEAR)==today.get(Calendar.DAY_OF_YEAR)){if(count<5)b.append("◯  ").append(o.optString("title")).append("\n");count++;}}
   if(b.length()==0)b.append("لا توجد مهام لليوم ✨");
   v.setTextViewText(R.id.widget_summary,"المتبقي: "+(total-done)+"  •  مهام اليوم: "+count);
   v.setTextViewText(R.id.widget_tasks,b.toString());
  }catch(Exception e){v.setTextViewText(R.id.widget_tasks,"افتح التطبيق لإضافة مهامك");}
  Intent open=new Intent(c,MainActivity.class);open.putExtra("ADD_TASK",true);PendingIntent pi=PendingIntent.getActivity(c,10,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);v.setOnClickPendingIntent(R.id.widget_add,pi);
  Intent launch=c.getPackageManager().getLaunchIntentForPackage(c.getPackageName());if(launch!=null){PendingIntent p=PendingIntent.getActivity(c,11,launch,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);v.setOnClickPendingIntent(R.id.widget_title,p);}
  m.updateAppWidget(id,v);
 }
}