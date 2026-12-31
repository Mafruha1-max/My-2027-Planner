package com.example.planner;
import android.app.*;import android.content.*;import android.os.*;import org.json.*;
public class Reminder extends BroadcastReceiver {
 static void channel(Context c){NotificationManager n=c.getSystemService(NotificationManager.class);n.createNotificationChannel(new NotificationChannel("reminders","Planner reminders",NotificationManager.IMPORTANCE_DEFAULT));}
 static Notification notification(Context c,String text){channel(c);return new Notification.Builder(c,"reminders").setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("My 2027 Planner").setContentText(text).setContentIntent(PendingIntent.getActivity(c,0,new Intent(c,Main.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT)).setAutoCancel(true).build();}
 static PendingIntent pi(Context c,int id,String text){return PendingIntent.getBroadcast(c,id,new Intent(c,Reminder.class).putExtra("text",text),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);}
 static void water(Context c,boolean on){AlarmManager a=c.getSystemService(AlarmManager.class);PendingIntent p=pi(c,1,"পানি পান করুন");a.cancel(p);if(on)a.setInexactRepeating(AlarmManager.RTC_WAKEUP,System.currentTimeMillis()+1800000,1800000,p);}
 static void prayers(Context c,String json){try{JSONArray arr=new JSONArray(json);for(int i=0;i<10;i++)c.getSystemService(AlarmManager.class).cancel(pi(c,10+i,""));for(int i=0;i<Math.min(10,arr.length());i++){JSONObject o=arr.getJSONObject(i);long t=o.getLong("time");if(t>System.currentTimeMillis())c.getSystemService(AlarmManager.class).setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,t,pi(c,10+i,o.getString("name")));}}catch(Exception ignored){}}
 public void onReceive(Context c,Intent i){String s=i.getStringExtra("text");if(s!=null)try{c.getSystemService(NotificationManager.class).notify(s.hashCode(),notification(c,s));}catch(SecurityException ignored){}}
}
