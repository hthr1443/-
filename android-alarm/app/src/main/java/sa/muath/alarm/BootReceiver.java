package sa.muath.alarm;
import android.content.*;
public class BootReceiver extends BroadcastReceiver { public void onReceive(Context c,Intent i){Scheduler.rescheduleAll(c);} }
