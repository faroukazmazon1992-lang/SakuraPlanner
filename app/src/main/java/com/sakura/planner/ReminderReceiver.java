package com.sakura.planner;
import android.content.*; import android.app.*; import android.os.*;
public class ReminderReceiver extends BroadcastReceiver { public void onReceive(Context c,Intent i){String title=i.getStringExtra("title"); Notification n=new Notification.Builder(c,"planner").setSmallIcon(android.R.drawable.ic_popup_reminder).setContentTitle("Sakura Planner").setContentText(title==null?"موعد مهم":title).setAutoCancel(true).build(); ((NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE)).notify((int)System.currentTimeMillis(),n);}}
