package io.github.abuelgasimmohamedsaeed.focus;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.util.Calendar;

/** Every day at 7 pm, right after Maghrib, the new day starts: a gentle note that it's time for your dhikr. */
public class Reminder extends BroadcastReceiver {
    static final String ACTION = "io.github.abuelgasimmohamedsaeed.focus.DHIKR";
    static final String CH = "dhikr";
    static final int ID = 3;

    /** On or off; when on, the next 7 pm is set. */
    static void set(Context c, boolean on) {
        c.getSharedPreferences("focus", Context.MODE_PRIVATE).edit().putBoolean("dhikrReminder", on).apply();
        AlarmManager am = c.getSystemService(AlarmManager.class);
        am.cancel(pending(c));
        if (on) schedule(c);
    }

    static boolean on(Context c) {
        return c.getSharedPreferences("focus", Context.MODE_PRIVATE).getBoolean("dhikrReminder", false);
    }

    static void schedule(Context c) {
        Calendar at = Calendar.getInstance();
        at.set(Calendar.HOUR_OF_DAY, 19);
        at.set(Calendar.MINUTE, 0);
        at.set(Calendar.SECOND, 0);
        at.set(Calendar.MILLISECOND, 0);
        if (at.getTimeInMillis() <= System.currentTimeMillis() + 1000) at.add(Calendar.DAY_OF_MONTH, 1);
        AlarmManager am = c.getSystemService(AlarmManager.class);
        PendingIntent p = pending(c);
        try {
            if (Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms())
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at.getTimeInMillis(), p);
            else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at.getTimeInMillis(), p);
        } catch (SecurityException e) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at.getTimeInMillis(), p);
        }
    }

    private static PendingIntent pending(Context c) {
        Intent i = new Intent(c, Reminder.class).setAction(ACTION);
        return PendingIntent.getBroadcast(c, 3, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    @Override
    public void onReceive(Context c, Intent i) {
        if (!ACTION.equals(i.getAction()) || !on(c)) return;
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        NotificationChannel ch = new NotificationChannel(CH, L.t(c, "Dhikr reminder", "تذكير الذِّكر"), NotificationManager.IMPORTANCE_DEFAULT);
        ch.setDescription(L.t(c, "At 7 pm, when the new day starts", "الساعة 7 مساءً، حين يبدأ اليوم الجديد"));
        nm.createNotificationChannel(ch);
        Notification n = new Notification.Builder(c, CH)
                .setSmallIcon(R.drawable.ic_stat_focus)
                .setContentTitle(L.t(c, "A new day has started", "بدأ يوم جديد"))
                .setContentText(L.t(c, "Time for your dhikr", "حان وقت أذكارك"))
                .setContentIntent(Engine.open(c))
                .setAutoCancel(true)
                .build();
        nm.notify(ID, n);
        schedule(c); // and tomorrow
    }
}
