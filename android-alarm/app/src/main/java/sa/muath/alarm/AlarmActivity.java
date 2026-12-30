package sa.muath.alarm;
import android.app.*;import android.content.*;import android.graphics.*;import android.graphics.drawable.*;import android.media.*;import android.os.*;import android.speech.tts.*;import android.view.*;import android.widget.*;import java.util.*;
public class AlarmActivity extends Activity {
  TextToSpeech tts;ToneGenerator tg;Handler h=new Handler(Looper.getMainLooper());boolean on=true;String text,speak,how;Vibrator vib;
  protected void onCreate(Bundle b){super.onCreate(b);
    if(Build.VERSION.SDK_INT>=27){setShowWhenLocked(true);setTurnScreenOn(true);KeyguardManager k=(KeyguardManager)getSystemService(KEYGUARD_SERVICE);if(k!=null)k.requestDismissKeyguard(this,null);}
    getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON|WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED|WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
    Intent i=getIntent();text=i.getStringExtra("text");speak=i.getStringExtra("speak");how=i.getStringExtra("how");if(text==null)text="منبه";if(speak==null)speak="";if(how==null||how.isEmpty())how="both";
    LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);l.setGravity(Gravity.CENTER);l.setPadding(60,60,60,60);
    l.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xffff5e3a,0xffff2d78}));
    TextView t=new TextView(this);t.setText("⏰ "+text);t.setTextSize(36);t.setTextColor(Color.WHITE);t.setGravity(Gravity.CENTER);t.setTypeface(Typeface.DEFAULT_BOLD);l.addView(t);
    TextView s=new TextView(this);s.setText(speak);s.setTextSize(20);s.setTextColor(0xeeffffff);s.setGravity(Gravity.CENTER);s.setPadding(0,30,0,80);l.addView(s);
    Button stop=btn("تمام، وقّف",0xffffffff,0xffff2d78);stop.setOnClickListener(v->finish());l.addView(stop);
    Button sn=btn("أجّل ٥ دقائق",0x33ffffff,0xffffffff);sn.setOnClickListener(v->{Scheduler.snooze(this,text,speak,how,5);finish();});l.addView(sn);
    setContentView(l);
    vib=(Vibrator)getSystemService(VIBRATOR_SERVICE);try{if(Build.VERSION.SDK_INT>=26)vib.vibrate(VibrationEffect.createWaveform(new long[]{0,600,500},0));}catch(Exception e){}
    try{tg=new ToneGenerator(AudioManager.STREAM_ALARM,100);}catch(Exception e){}
    AudioManager am=(AudioManager)getSystemService(AUDIO_SERVICE);try{am.setStreamVolume(AudioManager.STREAM_ALARM,am.getStreamMaxVolume(AudioManager.STREAM_ALARM)*8/10,0);}catch(Exception e){}
    tts=new TextToSpeech(this,st->{if(st==TextToSpeech.SUCCESS){tts.setLanguage(new Locale("ar"));if(Build.VERSION.SDK_INT>=21)tts.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build());
      tts.setOnUtteranceProgressListener(new UtteranceProgressListener(){public void onStart(String id){}public void onDone(String id){h.postDelayed(()->cycle(),1500);}public void onError(String id){h.postDelayed(()->cycle(),2000);}});}
      cycle();});
    h.postDelayed(this::finish,10*60*1000);}
  Button btn(String s,int bg,int fg){Button b=new Button(this);b.setText(s);b.setTextSize(20);b.setTextColor(fg);b.setAllCaps(false);GradientDrawable d=new GradientDrawable();d.setColor(bg);d.setCornerRadius(60);b.setBackground(d);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,180);p.setMargins(0,20,0,0);b.setLayoutParams(p);return b;}
  void cycle(){if(!on)return;
    if(!how.equals("voice")&&tg!=null){try{tg.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD,900);}catch(Exception e){}}
    if(how.equals("tone")){h.postDelayed(this::cycle,1800);return;}
    String said=text+(speak.isEmpty()?"":". "+speak);said=said.replaceAll("(\\d)(?=\\d{3})","$1 ");said=said.replaceAll("[\\u064B-\\u065F]","").replaceAll("([\\u0621-\\u0626\\u0628-\\u0648\\u064A])(?=[\\s.,،؟!:]|$)","$1\u0652");
    final String fs=said;h.postDelayed(()->{if(on&&tts!=null)tts.speak(fs,TextToSpeech.QUEUE_FLUSH,null,"a");},how.equals("voice")?0:1000);}
  protected void onDestroy(){on=false;h.removeCallbacksAndMessages(null);try{tts.stop();tts.shutdown();}catch(Exception e){}try{tg.release();}catch(Exception e){}try{vib.cancel();}catch(Exception e){}
    try{((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).cancel(7);}catch(Exception e){}super.onDestroy();}
}
