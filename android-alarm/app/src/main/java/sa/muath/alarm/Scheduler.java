package sa.muath.alarm;
import android.app.*;import android.content.*;import android.os.Build;import org.json.*;import java.util.*;
public class Scheduler {
  static SharedPreferences prefs(Context c){return c.getSharedPreferences("alarms",Context.MODE_PRIVATE);}
  static long next(JSONObject o,long now){
    long at=o.optLong("at");String rep=o.optString("rep","");
    long step=rep.equals("d")?86400000L:rep.equals("w")?604800000L:rep.equals("h")?3600000L:0;
    if(at>now)return at;
    if(step>0){while(at<=now)at+=step;return at;}
    JSONArray d=o.optJSONArray("days");
    if(d!=null&&d.length()>0){Calendar c=Calendar.getInstance();c.setTimeInMillis(at);
      for(int i=0;i<400;i++){c.add(Calendar.DAY_OF_MONTH,1);int wd=c.get(Calendar.DAY_OF_WEEK)-1;
        for(int k=0;k<d.length();k++)if(d.optInt(k)==wd&&c.getTimeInMillis()>now)return c.getTimeInMillis();}}
    return -1;}
  static PendingIntent pi(Context c,int code,JSONObject o){
    Intent i=new Intent(c,AlarmReceiver.class);i.putExtra("text",o.optString("text"));i.putExtra("speak",o.optString("speak"));i.putExtra("how",o.optString("how","both"));
    return PendingIntent.getBroadcast(c,code,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
  static void set(Context c,long at,PendingIntent p){
    AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
    PendingIntent show=PendingIntent.getActivity(c,0,new Intent(c,MainActivity.class),PendingIntent.FLAG_IMMUTABLE);
    try{if(Build.VERSION.SDK_INT>=31&&!am.canScheduleExactAlarms())am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,p);else am.setAlarmClock(new AlarmManager.AlarmClockInfo(at,show),p);}catch(Exception e){am.set(AlarmManager.RTC_WAKEUP,at,p);}}
  static void rescheduleAll(Context c){
    SharedPreferences sp=prefs(c);AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
    for(String s:sp.getString("codes","").split(",")){if(s.isEmpty())continue;try{int code=Integer.parseInt(s);Intent i=new Intent(c,AlarmReceiver.class);PendingIntent p=PendingIntent.getBroadcast(c,code,i,PendingIntent.FLAG_NO_CREATE|PendingIntent.FLAG_IMMUTABLE);if(p!=null){am.cancel(p);p.cancel();}}catch(Exception e){}}
    StringBuilder codes=new StringBuilder();long now=System.currentTimeMillis();
    try{JSONArray a=new JSONArray(sp.getString("list","[]"));
      for(int k=0;k<a.length();k++){JSONObject o=a.getJSONObject(k);if(!o.optBoolean("on",true))continue;long t=next(o,now);if(t<0)continue;
        int code=Math.abs(o.optString("id").hashCode())%1000000+1000;set(c,t,pi(c,code,o));codes.append(code).append(",");}}catch(Exception e){}
    sp.edit().putString("codes",codes.toString()).apply();}
  static void snooze(Context c,String text,String speak,String how,int mins){
    try{JSONObject o=new JSONObject();o.put("text",text);o.put("speak",speak);o.put("how",how);set(c,System.currentTimeMillis()+mins*60000L,pi(c,999,o));}catch(Exception e){}}
}
