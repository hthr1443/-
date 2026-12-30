package sa.muath.alarm;
import android.app.*;import android.content.*;import android.os.Build;
public class AlarmReceiver extends BroadcastReceiver {
  public void onReceive(Context c,Intent in){
    Intent a=new Intent(c,AlarmActivity.class);a.putExtras(in);a.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP);
    NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
    if(Build.VERSION.SDK_INT>=26){NotificationChannel ch=new NotificationChannel("alarm","المنبهات",NotificationManager.IMPORTANCE_HIGH);ch.setSound(null,null);ch.enableVibration(true);nm.createNotificationChannel(ch);}
    PendingIntent full=PendingIntent.getActivity(c,1,a,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
    Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(c,"alarm"):new Notification.Builder(c);
    b.setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle(in.getStringExtra("text")).setContentText(in.getStringExtra("speak")).setCategory(Notification.CATEGORY_ALARM).setPriority(Notification.PRIORITY_MAX).setFullScreenIntent(full,true).setContentIntent(full).setAutoCancel(true);
    try{nm.notify(7,b.build());}catch(Exception e){}
    try{c.startActivity(a);}catch(Exception e){}
    Scheduler.rescheduleAll(c);}
}
