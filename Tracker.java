package com.example.planner;
import android.app.*;import android.content.*;import android.hardware.*;import android.os.*;import org.json.*;import java.text.SimpleDateFormat;import java.util.*;
public class Tracker extends Service implements SensorEventListener {
 SensorManager sm; SharedPreferences prefs; long last=-1; BroadcastReceiver screen;
 public void onCreate(){super.onCreate();prefs=getSharedPreferences("tracker",0);startForeground(42,Reminder.notification(this,"Step and screen-off tracking active"));sm=getSystemService(SensorManager.class);Sensor s=sm.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);if(s!=null)sm.registerListener(this,s,SensorManager.SENSOR_DELAY_NORMAL);
 screen=new BroadcastReceiver(){public void onReceive(Context c,Intent i){long now=System.currentTimeMillis();if(Intent.ACTION_SCREEN_OFF.equals(i.getAction()))prefs.edit().putLong("off",now).apply();else if(Intent.ACTION_SCREEN_ON.equals(i.getAction())){long off=prefs.getLong("off",0);if(off>0){rest(off,now);prefs.edit().remove("off").apply();}}}};IntentFilter f=new IntentFilter();f.addAction(Intent.ACTION_SCREEN_OFF);f.addAction(Intent.ACTION_SCREEN_ON);registerReceiver(screen,f);}
 String day(long t){return new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date(t));}
 void rest(long start,long end){for(long t=start;t<end;){Calendar c=Calendar.getInstance();c.setTimeInMillis(t);int h=c.get(Calendar.HOUR_OF_DAY);c.set(Calendar.MINUTE,0);c.set(Calendar.SECOND,0);c.set(Calendar.MILLISECOND,0);c.add(Calendar.HOUR_OF_DAY,1);long next=Math.min(end,c.getTimeInMillis());if(h>=21||h<7){String k="rest"+day(t);prefs.edit().putLong(k,prefs.getLong(k,0)+next-t).apply();}t=next;}}
 public void onSensorChanged(SensorEvent e){long v=(long)e.values[0],now=System.currentTimeMillis();if(last<0)last=v;long delta=v-last;if(delta>=0){String k="steps"+day(now);prefs.edit().putLong(k,prefs.getLong(k,0)+delta).apply();}last=v;}
 public void onAccuracyChanged(Sensor s,int a){} public IBinder onBind(Intent i){return null;}
 public void onDestroy(){if(sm!=null)sm.unregisterListener(this);if(screen!=null)unregisterReceiver(screen);super.onDestroy();}
 public int onStartCommand(Intent i,int flags,int id){return START_NOT_STICKY;}
}
