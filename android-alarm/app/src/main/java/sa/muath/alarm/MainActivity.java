package sa.muath.alarm;
import android.app.*;import android.content.*;import android.content.pm.PackageManager;import android.net.Uri;import android.os.*;import android.provider.Settings;import android.webkit.*;
public class MainActivity extends Activity {
  WebView w;
  public class Bridge {
    @JavascriptInterface public void sync(String json){Scheduler.prefs(MainActivity.this).edit().putString("list",json).apply();Scheduler.rescheduleAll(MainActivity.this);}
    @JavascriptInterface public boolean ok(){return true;}
  }
  protected void onCreate(Bundle b){super.onCreate(b);
    w=new WebView(this);WebSettings s=w.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setMediaPlaybackRequiresUserGesture(false);s.setAllowFileAccess(true);
    w.setWebChromeClient(new WebChromeClient(){public void onPermissionRequest(PermissionRequest r){r.grant(r.getResources());}});
    w.setWebViewClient(new WebViewClient(){public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){Uri u=r.getUrl();if(!"file".equals(u.getScheme())){try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception e){}return true;}return false;}});
    w.addJavascriptInterface(new Bridge(),"AndroidAlarm");
    w.loadUrl("file:///android_asset/www/index.html");setContentView(w);
    if(Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS","android.permission.RECORD_AUDIO"},1);
    if(Build.VERSION.SDK_INT>=31){AlarmManager am=(AlarmManager)getSystemService(ALARM_SERVICE);if(!am.canScheduleExactAlarms()){try{startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,Uri.parse("package:"+getPackageName())));}catch(Exception e){}}}
    if(Build.VERSION.SDK_INT>=34){NotificationManager nm=getSystemService(NotificationManager.class);if(!nm.canUseFullScreenIntent()){try{startActivity(new Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,Uri.parse("package:"+getPackageName())));}catch(Exception e){}}}
  }
  public void onBackPressed(){if(w.canGoBack())w.goBack();else super.onBackPressed();}
}
