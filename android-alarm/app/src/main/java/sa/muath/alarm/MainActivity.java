package sa.muath.alarm;
import android.app.*;import android.content.*;import android.content.pm.PackageManager;import android.net.Uri;import android.os.*;import android.provider.Settings;import android.webkit.*;import android.webkit.URLUtil;import androidx.webkit.WebViewAssetLoader;import android.content.ContentValues;import android.provider.MediaStore;import android.util.Base64;import android.widget.Toast;import java.io.*;
public class MainActivity extends Activity {
  ValueCallback<Uri[]> fileCb;static final int FILE_REQ=77;
  WebView w;static final String HOST="appassets.androidplatform.net";
  public class Bridge {
    @JavascriptInterface public void sync(String json){Scheduler.prefs(MainActivity.this).edit().putString("list",json).apply();Scheduler.rescheduleAll(MainActivity.this);}
    @JavascriptInterface public boolean ok(){return true;}
    @JavascriptInterface public void bubble(boolean on){Scheduler.prefs(MainActivity.this).edit().putBoolean("bubble",on).apply();if(on&&Build.VERSION.SDK_INT>=23&&!Settings.canDrawOverlays(MainActivity.this))askOverlay();}
    @JavascriptInterface public void saveFile(String b64,String name,String mime){try{byte[] data=Base64.decode(b64,Base64.DEFAULT);if(name==null||name.isEmpty())name="naft-file";
      if(Build.VERSION.SDK_INT>=29){ContentValues cv=new ContentValues();cv.put(MediaStore.Downloads.DISPLAY_NAME,name);cv.put(MediaStore.Downloads.MIME_TYPE,mime==null||mime.isEmpty()?"application/octet-stream":mime);Uri u=getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,cv);try(OutputStream o=getContentResolver().openOutputStream(u)){o.write(data);}}
      else{File d=Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);d.mkdirs();try(FileOutputStream o=new FileOutputStream(new File(d,name))){o.write(data);}}
      final String n=name;runOnUiThread(()->Toast.makeText(MainActivity.this,"انحفظ في التنزيلات: "+n,Toast.LENGTH_LONG).show());}catch(Exception e){runOnUiThread(()->Toast.makeText(MainActivity.this,"ما قدرت أحفظ الملف",Toast.LENGTH_LONG).show());}}
    @JavascriptInterface public boolean bubbleOn(){return Scheduler.prefs(MainActivity.this).getBoolean("bubble",true);}
  }
  void askOverlay(){try{startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));}catch(Exception e){}}
  protected void onCreate(Bundle b){super.onCreate(b);
    final WebViewAssetLoader al=new WebViewAssetLoader.Builder().setDomain(HOST).addPathHandler("/assets/",new WebViewAssetLoader.AssetsPathHandler(this)).build();
    w=new WebView(this);WebSettings s=w.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setDatabaseEnabled(true);s.setMediaPlaybackRequiresUserGesture(false);
    w.setWebChromeClient(new WebChromeClient(){public void onPermissionRequest(PermissionRequest r){r.grant(r.getResources());}
      public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams fp){if(fileCb!=null)fileCb.onReceiveValue(null);fileCb=cb;
        Intent i;try{i=fp.createIntent();i.addCategory(Intent.CATEGORY_OPENABLE);if(fp.getMode()==FileChooserParams.MODE_OPEN_MULTIPLE)i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,true);String[] t=fp.getAcceptTypes();if(t==null||t.length==0||(t.length==1&&t[0].isEmpty()))i.setType("*/*");
          startActivityForResult(Intent.createChooser(i,"اختر ملف"),FILE_REQ);}catch(Exception e){fileCb=null;return false;}return true;}});
    w.setDownloadListener((url,ua,cd,mime,len)->{if(url.startsWith("blob:")||url.startsWith("data:")){String js="(async()=>{try{const r=await fetch('"+url+"');const b=await r.blob();const fr=new FileReader();fr.onload=()=>AndroidAlarm.saveFile(fr.result.split(',')[1],'"+URLUtil.guessFileName(url,cd,mime)+"',b.type);fr.readAsDataURL(b)}catch(e){}})()";w.evaluateJavascript(js,null);}else{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}catch(Exception e){}}});
    w.addJavascriptInterface(new Bridge(),"AndroidAlarm");
    w.setWebViewClient(new WebViewClient(){
      public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){return al.shouldInterceptRequest(r.getUrl());}
      public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){Uri u=r.getUrl();if(!HOST.equals(u.getHost())){try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception e){}return true;}return false;}
      public void onPageFinished(WebView v,String url){v.evaluateJavascript("(function(){if(window.__dlShim)return;window.__dlShim=1;document.addEventListener('click',function(e){var a=e.target.closest&&e.target.closest('a[download]');if(!a||!a.href)return;var h=a.href;if(!/^(blob:|data:)/.test(h))return;e.preventDefault();e.stopPropagation();fetch(h).then(r=>r.blob()).then(b=>{var fr=new FileReader();fr.onload=function(){AndroidAlarm.saveFile(fr.result.split(',')[1],a.getAttribute('download')||'file',b.type)};fr.readAsDataURL(b)})},true);var oc=HTMLAnchorElement.prototype.click;HTMLAnchorElement.prototype.click=function(){if(this.hasAttribute('download')&&/^(blob:|data:)/.test(this.href)){var a=this;fetch(a.href).then(r=>r.blob()).then(b=>{var fr=new FileReader();fr.onload=function(){AndroidAlarm.saveFile(fr.result.split(',')[1],a.getAttribute('download')||'file',b.type)};fr.readAsDataURL(b)});return}return oc.call(this)}})()",null);}});
    w.loadUrl("https://"+HOST+"/assets/www/"+BuildConfig.START);setContentView(w);
    SharedPreferences sp=Scheduler.prefs(this);boolean first=!sp.getBoolean("asked",false);
    if(Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS","android.permission.RECORD_AUDIO"},1);
    if(first){sp.edit().putBoolean("asked",true).apply();
      if(Build.VERSION.SDK_INT>=23&&!Settings.canDrawOverlays(this))askOverlay();
      if(Build.VERSION.SDK_INT>=34){NotificationManager nm=getSystemService(NotificationManager.class);if(!nm.canUseFullScreenIntent()){try{startActivity(new Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,Uri.parse("package:"+getPackageName())));}catch(Exception e){}}}
      if(Build.VERSION.SDK_INT>=31){AlarmManager am=(AlarmManager)getSystemService(ALARM_SERVICE);if(!am.canScheduleExactAlarms()){try{startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,Uri.parse("package:"+getPackageName())));}catch(Exception e){}}}}
  }
  protected void onActivityResult(int rq,int rc,Intent data){super.onActivityResult(rq,rc,data);if(rq!=FILE_REQ||fileCb==null)return;Uri[] res=null;
    if(rc==RESULT_OK&&data!=null){if(data.getClipData()!=null){int n=data.getClipData().getItemCount();res=new Uri[n];for(int i=0;i<n;i++)res[i]=data.getClipData().getItemAt(i).getUri();}else if(data.getData()!=null)res=new Uri[]{data.getData()};}
    fileCb.onReceiveValue(res);fileCb=null;}
  protected void onStart(){super.onStart();try{stopService(new Intent(this,BubbleService.class));}catch(Exception e){}}
  protected void onStop(){super.onStop();if(isFinishing())return;if(Scheduler.prefs(this).getBoolean("bubble",true)&&(Build.VERSION.SDK_INT<23||Settings.canDrawOverlays(this))){try{Intent i=new Intent(this,BubbleService.class);if(Build.VERSION.SDK_INT>=26)startForegroundService(i);else startService(i);}catch(Exception e){}}}
  public void onBackPressed(){if(w.canGoBack())w.goBack();else moveTaskToBack(true);}
}
