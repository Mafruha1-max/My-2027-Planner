package com.example.planner;
import android.app.*; import android.os.*; import android.content.*; import android.webkit.*; import android.Manifest; import android.content.pm.PackageManager;
public class Main extends Activity {
 WebView web;
 public void onCreate(Bundle b){super.onCreate(b); web=new WebView(this);setContentView(web); WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setGeolocationEnabled(true);web.setWebViewClient(new WebViewClient(){public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){if("https".equals(r.getUrl().getScheme())){try{startActivity(new Intent(Intent.ACTION_VIEW,r.getUrl()));}catch(Exception ignored){}}return true;}});web.setWebChromeClient(new WebChromeClient(){public void onGeolocationPermissionsShowPrompt(String origin,GeolocationPermissions.Callback cb){if(checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED)cb.invoke(origin,true,false);else{geoOrigin=origin;geoCb=cb;requestPermissions(new String[]{Manifest.permission.ACCESS_COARSE_LOCATION,Manifest.permission.ACCESS_FINE_LOCATION},2);}}});web.addJavascriptInterface(new Bridge(),"Android");web.loadUrl("file:///android_asset/index.html"); }
 String geoOrigin; GeolocationPermissions.Callback geoCb;
 public void onRequestPermissionsResult(int code,String[] p,int[] g){super.onRequestPermissionsResult(code,p,g);if(code==2&&geoCb!=null){geoCb.invoke(geoOrigin,checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED,false);geoCb=null;}if(code==3&&checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION)==PackageManager.PERMISSION_GRANTED)startTracker();}
 void startTracker(){startForegroundService(new Intent(this,Tracker.class));}
 class Bridge {
 @JavascriptInterface public void permissions(){runOnUiThread(()->{if(Build.VERSION.SDK_INT>=33)requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},1);});}
 @JavascriptInterface public void start(){runOnUiThread(()->{if(Build.VERSION.SDK_INT>=29&&checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.ACTIVITY_RECOGNITION},3);else startTracker();});}
 @JavascriptInterface public void stop(){stopService(new Intent(Main.this,Tracker.class));}
 @JavascriptInterface public String stats(){java.text.SimpleDateFormat f=new java.text.SimpleDateFormat("yyyy-MM-dd",java.util.Locale.US);String d=f.format(new java.util.Date());android.content.SharedPreferences p=getSharedPreferences("tracker",0);org.json.JSONObject o=new org.json.JSONObject();try{o.put("steps",p.getLong("steps"+d,0));o.put("rest",p.getLong("rest"+d,0));}catch(Exception ignored){}return o.toString();}
 @JavascriptInterface public void water(boolean on){Reminder.water(Main.this,on);}
 @JavascriptInterface public void prayers(String json){Reminder.prayers(Main.this,json);}
 }
}
