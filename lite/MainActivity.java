package com.panda.alerts;

import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.*;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {
    private FrameLayout preview;
    private EditText message, minutes;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private Runnable removePreview;
    private int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
    @Override public void onCreate(Bundle saved){
        super.onCreate(saved);
        ScrollView scroll=new ScrollView(this);
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20),dp(52),dp(20),dp(36));
        root.setBackgroundColor(0xfff4faf4);scroll.addView(root);setContentView(scroll);
        TextView title=new TextView(this);title.setText("Panda Alerts Lite");title.setTextSize(30);title.setTextColor(0xff183b2b);root.addView(title);
        TextView info=new TextView(this);info.setText("Realistic panda and bamboo • v1.2\nYour own reminders, without reading other apps.");info.setTextSize(16);root.addView(info);
        preview=new FrameLayout(this);root.addView(preview,new LinearLayout.LayoutParams(-1,dp(214)));
        message=new EditText(this);message.setHint("Reminder message");message.setText("Time for a break!");message.setSingleLine(true);message.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(160)});root.addView(message);
        minutes=new EditText(this);minutes.setHint("Minutes (1–1440)");minutes.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);minutes.setText("5");root.addView(minutes);
        button(root,"Preview panda alert",v->showPanda(messageText()));
        button(root,"Enable reminder notifications",v->requestNotifications());
        button(root,"Schedule reminder",v->schedule());
        button(root,"Cancel pending reminder",v->{getSystemService(AlarmManager.class).cancel(alarmIntent(""));Toast.makeText(this,"Pending reminder canceled",Toast.LENGTH_SHORT).show();});
        TextView privacy=new TextView(this);privacy.setText("Private by design: no notification-reading access, no overlay permission, no internet access. Tap your reminder notification to see the panda animation. Android battery management may delay reminders; restarting your phone clears pending reminders.");privacy.setPadding(0,dp(16),0,0);root.addView(privacy);
        ReminderReceiver.channel(this);
        showPanda(getIntent().getStringExtra("message")==null?"Welcome to Panda Alerts!":getIntent().getStringExtra("message"));
    }
    private String messageText(){String s=message.getText().toString().trim();return s.isEmpty()?"Time for a break!":s;}
    private void button(LinearLayout root,String name,View.OnClickListener action){Button b=new Button(this);b.setText(name);b.setAllCaps(false);b.setOnClickListener(action);root.addView(b,new LinearLayout.LayoutParams(-1,dp(52)));}
    private void showPanda(String text){if(removePreview!=null)handler.removeCallbacks(removePreview);preview.removeAllViews();preview.addView(new PandaView(this,"Panda Alerts",text),new FrameLayout.LayoutParams(-1,-1));removePreview=()->preview.removeAllViews();handler.postDelayed(removePreview,6650);}
    private boolean allowed(){return Build.VERSION.SDK_INT<33||checkSelfPermission("android.permission.POST_NOTIFICATIONS")==PackageManager.PERMISSION_GRANTED;}
    private void requestNotifications(){if(!allowed())requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},12);else Toast.makeText(this,"Notifications enabled",Toast.LENGTH_SHORT).show();}
    private PendingIntent alarmIntent(String text){Intent i=new Intent(this,ReminderReceiver.class).putExtra("message",text);return PendingIntent.getBroadcast(this,1,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
    private void schedule(){if(!allowed()){requestNotifications();Toast.makeText(this,"Allow notifications, then tap Schedule reminder again",Toast.LENGTH_LONG).show();return;}
        int delay;try{delay=Integer.parseInt(minutes.getText().toString());}catch(Exception e){delay=0;}
        if(delay<1||delay>1440){minutes.setError("Enter 1 to 1440 minutes");return;}
        getSystemService(AlarmManager.class).setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP,SystemClock.elapsedRealtime()+delay*60000L,alarmIntent(messageText()));
        Toast.makeText(this,"Reminder scheduled for about "+delay+" minute(s)",Toast.LENGTH_LONG).show();showPanda("Reminder scheduled!");
    }
    @Override protected void onDestroy(){handler.removeCallbacksAndMessages(null);super.onDestroy();}
}
