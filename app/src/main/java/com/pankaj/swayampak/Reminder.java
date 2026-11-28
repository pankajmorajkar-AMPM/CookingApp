package com.pankaj.swayampak;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import java.util.Calendar;

public class Reminder extends BroadcastReceiver {
    static final String CH = "daily";

    static PendingIntent pi(Context c) {
        return PendingIntent.getBroadcast(c, 0, new Intent(c, Reminder.class),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
    static void set(Context c, int h, int m) {
        c.getSharedPreferences("rem", 0).edit().putInt("h", h).putInt("m", m).putBoolean("on", true).apply();
        schedule(c, h, m);
    }
    static void schedule(Context c, int h, int m) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, h); cal.set(Calendar.MINUTE, m); cal.set(Calendar.SECOND, 0);
        if (cal.getTimeInMillis() <= System.currentTimeMillis()) cal.add(Calendar.DAY_OF_YEAR, 1);
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am != null) am.setInexactRepeating(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), AlarmManager.INTERVAL_DAY, pi(c));
    }
    static void cancel(Context c) {
        c.getSharedPreferences("rem", 0).edit().putBoolean("on", false).apply();
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am != null) am.cancel(pi(c));
    }
    static void restore(Context c) {
        SharedPreferences p = c.getSharedPreferences("rem", 0);
        if (p.getBoolean("on", false)) schedule(c, p.getInt("h", 19), p.getInt("m", 0));
    }

    @Override
    public void onReceive(Context c, Intent in) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(in.getAction())) { restore(c); return; }
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        if (Build.VERSION.SDK_INT >= 26)
            nm.createNotificationChannel(new NotificationChannel(CH, "रोजची आठवण", NotificationManager.IMPORTANCE_DEFAULT));
        PendingIntent open = PendingIntent.getActivity(c, 1, new Intent(c, MainActivity.class),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(c, CH) : new Notification.Builder(c);
        b.setSmallIcon(R.drawable.ic_stat)
         .setContentTitle("🍳 आजचा स्वयंपाक धडा")
         .setContentText("५ मिनिटे द्या — तुमची 🔥 साखळी तुटू देऊ नका!")
         .setAutoCancel(true)
         .setContentIntent(open);
        nm.notify(7, b.build());
    }
}
