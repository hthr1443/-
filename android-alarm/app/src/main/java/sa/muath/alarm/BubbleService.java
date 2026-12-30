package sa.muath.alarm;
import android.app.*;import android.content.*;import android.content.pm.ServiceInfo;import android.graphics.*;import android.graphics.drawable.*;import android.os.*;import android.provider.Settings;import android.view.*;import android.widget.*;
public class BubbleService extends Service {
  WindowManager wm;TextView v;WindowManager.LayoutParams lp;
  public IBinder onBind(Intent i){return null;}
  public int onStartCommand(Intent in,int f,int id){
    if(in!=null&&"hide".equals(in.getAction())){getSharedPreferences("alarms",MODE_PRIVATE).edit().putBoolean("bubble",false).apply();stopSelf();return START_NOT_STICKY;}
    if(Build.VERSION.SDK_INT>=23&&!Settings.canDrawOverlays(this)){stopSelf();return START_NOT_STICKY;}
    NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);
    if(Build.VERSION.SDK_INT>=26)nm.createNotificationChannel(new NotificationChannel("bubble","الفقاعة",NotificationManager.IMPORTANCE_MIN));
    PendingIntent hide=PendingIntent.getService(this,3,new Intent(this,BubbleService.class).setAction("hide"),PendingIntent.FLAG_IMMUTABLE);
    PendingIntent openI=PendingIntent.getActivity(this,4,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE);
    Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(this,"bubble"):new Notification.Builder(this);
    b.setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle(getString(R.string.app_name)+": الفقاعة شغّالة").setContentText("اضغط الفقاعة عشان ترجع للتطبيق").setContentIntent(openI).addAction(0,"أخفِ الفقاعة",hide);
    try{if(Build.VERSION.SDK_INT>=34)startForeground(2,b.build(),ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);else startForeground(2,b.build());}catch(Exception e){stopSelf();return START_NOT_STICKY;}
    if(v==null)show();return START_NOT_STICKY;}
  int dp(int x){return (int)(x*getResources().getDisplayMetrics().density);}
  void show(){
    wm=(WindowManager)getSystemService(WINDOW_SERVICE);v=new TextView(this);v.setText(BuildConfig.BUB);v.setTextSize(22);v.setGravity(Gravity.CENTER);v.setTextColor(Color.WHITE);
    GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xffff5e3a,0xffff2d78});g.setShape(GradientDrawable.OVAL);v.setBackground(g);if(Build.VERSION.SDK_INT>=21)v.setElevation(dp(8));
    int type=Build.VERSION.SDK_INT>=26?WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY:WindowManager.LayoutParams.TYPE_PHONE;
    lp=new WindowManager.LayoutParams(dp(52),dp(52),type,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,PixelFormat.TRANSLUCENT);
    lp.gravity=Gravity.TOP|Gravity.START;SharedPreferences sp=getSharedPreferences("alarms",MODE_PRIVATE);int W=getResources().getDisplayMetrics().widthPixels;lp.x=sp.getInt("bx",W-dp(64));lp.y=sp.getInt("by",dp(300));
    v.setOnTouchListener(new View.OnTouchListener(){float sx,sy;int ox,oy;boolean mv;
      public boolean onTouch(View view,MotionEvent e){switch(e.getAction()){
        case MotionEvent.ACTION_DOWN:sx=e.getRawX();sy=e.getRawY();ox=lp.x;oy=lp.y;mv=false;return true;
        case MotionEvent.ACTION_MOVE:float dx=e.getRawX()-sx,dy=e.getRawY()-sy;if(Math.abs(dx)+Math.abs(dy)>dp(6))mv=true;lp.x=ox+(int)dx;lp.y=oy+(int)dy;try{wm.updateViewLayout(v,lp);}catch(Exception ex){}return true;
        case MotionEvent.ACTION_UP:if(!mv){Intent i=new Intent(BubbleService.this,MainActivity.class);i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);startActivity(i);stopSelf();return true;}
          int Wd=getResources().getDisplayMetrics().widthPixels,Hd=getResources().getDisplayMetrics().heightPixels;lp.x=lp.x+dp(26)<Wd/2?dp(8):Wd-dp(60);lp.y=Math.max(dp(40),Math.min(lp.y,Hd-dp(140)));try{wm.updateViewLayout(v,lp);}catch(Exception ex){}
          getSharedPreferences("alarms",MODE_PRIVATE).edit().putInt("bx",lp.x).putInt("by",lp.y).apply();return true;}return false;}});
    try{wm.addView(v,lp);}catch(Exception e){stopSelf();}}
  public void onDestroy(){try{if(v!=null)wm.removeView(v);}catch(Exception e){}v=null;super.onDestroy();}
}
