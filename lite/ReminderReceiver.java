package com.panda.alerts;

import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.Build;

public class ReminderReceiver extends BroadcastReceiver {
    static void channel(Context c){c.getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel("reminders","Panda reminders",NotificationManager.IMPORTANCE_DEFAULT));}
    @Override public void onReceive(Context c,Intent intent){
        if(Build.VERSION.SDK_INT>=33&&c.checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=PackageManager.PERMISSION_GRANTED)return;
        String message=intent.getStringExtra("message");if(message==null||message.isEmpty())message="Time for a break!";
        channel(c);
        Intent open=new Intent(c,MainActivity.class).putExtra("message",message).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent tap=PendingIntent.getActivity(c,2,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        Notification n=new Notification.Builder(c,"reminders").setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("Panda reminder").setContentText(message).setStyle(new Notification.BigTextStyle().bigText(message)).setContentIntent(tap).setAutoCancel(true).build();
        c.getSystemService(NotificationManager.class).notify(1,n);
    }
}
