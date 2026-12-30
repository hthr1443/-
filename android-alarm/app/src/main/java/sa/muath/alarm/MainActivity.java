package sa.muath.alarm;
import android.app.*;import android.content.*;import android.content.pm.PackageManager;import android.net.Uri;import android.os.*;import android.provider.Settings;import android.webkit.*;import androidx.webkit.WebViewAssetLoader;
public class MainActivity extends Activity {
  WebView w;static final String HOST="appassets.androidplatform.net";
  public class Bridge {
    @JavascriptInterface public void sync(String json){Scheduler.prefs(MainActivity.this).edit().putString("list",json).apply();Scheduler.rescheduleAll(MainActivity.this);}
    @JavascriptInterface public boolean ok(){return true;}
    @JavascriptInterface public void bubble(boolean on){Scheduler.prefs(MainActivity.this).edit().putBoolean("bubble",on).apply();if(on&&Build.VERSION.SDK_INT>=23&&!Settings.canDrawOverlays(MainActivity.this))askOverlay();}
    @JavascriptInterface public boolean bubbleOn(){return Scheduler.prefs(MainActivity.this).getBoolean("bubble",true);}
  }
  void askOverlay(){try{startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));}catch(Exception e){}}
  protected void onCreate(Bundle b){super.onCreate(b);
    final WebViewAssetLoader al=new WebViewAssetLoader.Builder().setDomain(HOST).addPathHandler("/assets/",new WebViewAssetLoader.AssetsPathHandler(this)).build();
    w=new WebView(this);WebSettings s=w.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setDatabaseEnabled(true);s.setMediaPlaybackRequiresUserGesture(false);
    w.setWebChromeClient(new WebChromeClient(){public void onPermissionRequest(PermissionRequest r){r.grant(r.getResources());}});
    w.setWebViewClient(new WebViewClient(){
      public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){return al.shouldInterceptRequest(r.getUrl());}
      public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){Uri u=r.getUrl();if(!HOST.equals(u.getHost())){try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception e){}return true;}return false;}});
    w.addJavascriptInterface(new Bridge(),"AndroidAlarm");
    w.loadUrl("https://"+HOST+"/assets/www/"+BuildConfig.START);setContentView(w);
    SharedPreferences sp=Scheduler.prefs(this);boolean first=!sp.getBoolean("asked",false);
    if(Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS","android.permission.RECORD_AUDIO"},1);
    if(first){sp.edit().putBoolean("asked",true).apply();
      if(Build.VERSION.SDK_INT>=23&&!Settings.canDrawOverlays(this))askOverlay();
      if(Build.VERSION.SDK_INT>=34){NotificationManager nm=getSystemService(NotificationManager.class);if(!nm.canUseFullScreenIntent()){try{startActivity(new Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,Uri.parse("package:"+getPackageName())));}catch(Exception e){}}}
      if(Build.VERSION.SDK_INT>=31){AlarmManager am=(AlarmManager)getSystemService(ALARM_SERVICE);if(!am.canScheduleExactAlarms()){try{startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,Uri.parse("package:"+getPackageName())));}catch(Exception e){}}}}
  }
  protected void onStart(){super.onStart();try{stopService(new Intent(this,BubbleService.class));}catch(Exception e){}}
  protected void onStop(){super.onStop();if(isFinishing())return;if(Scheduler.prefs(this).getBoolean("bubble",true)&&(Build.VERSION.SDK_INT<23||Settings.canDrawOverlays(this))){try{Intent i=new Intent(this,BubbleService.class);if(Build.VERSION.SDK_INT>=26)startForegroundService(i);else startService(i);}catch(Exception e){}}}
  public void onBackPressed(){if(w.canGoBack())w.goBack();else moveTaskToBack(true);}
}
