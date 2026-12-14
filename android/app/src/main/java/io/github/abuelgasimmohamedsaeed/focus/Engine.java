package io.github.abuelgasimmohamedsaeed.focus;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Icon;
import android.media.AudioAttributes;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Bells, alarms and notifications for a running sit. */
final class Engine {
    static final String CH_LIVE = "live", CH_ALERT = "alert", CH_CHECK = "check";
    static final int ID_LIVE = 1, ID_ALERT = 2, ID_CHECK = 3;
    static final String START = "start", INTERVAL = "interval", END = "end", CHECK = "check", STOPPED = "stopped";
    /** Count-up: "Still focusing?" every 30 minutes of sitting; no Yes within 5 minutes ends the sit at the last Yes. The 3-hour line is the last check. */
    static final long CHECK_MS = 30 * 60000L, GRACE_MS = 5 * 60000L, CAP_MS = 180 * 60000L;
    /** The check runs in a count-up (from the start, up to 3 hours) and in the extra time after a goal (from the goal's end, no limit). */
    static long base(Sit s) { return s.open ? s.startAt : s.endAt; }
    static long cap(Sit s) { return s.open ? CAP_MS : Long.MAX_VALUE / 4; }
    static final String ACTION_ALARM = "io.github.abuelgasimmohamedsaeed.focus.ALARM";
    static final String ACTION_YES = "io.github.abuelgasimmohamedsaeed.focus.YES";

    private Engine() {}

    static void channels(Context c) {
        NotificationChannel live = new NotificationChannel(CH_LIVE, "Running timer", NotificationManager.IMPORTANCE_LOW);
        live.setDescription("Time left while a sit is running");
        live.setShowBadge(false);
        live.setSound(null, null);
        NotificationChannel alert = new NotificationChannel(CH_ALERT, "Time's up", NotificationManager.IMPORTANCE_HIGH);
        alert.setDescription("When a sit finishes");
        alert.setSound(null, null); // Focus plays the bell you chose itself
        alert.enableVibration(true);
        alert.setVibrationPattern(new long[]{0, 400, 200, 400});
        NotificationChannel check = new NotificationChannel(CH_CHECK, "Still focusing?", NotificationManager.IMPORTANCE_HIGH);
        check.setDescription("Every 30 minutes of a count-up sit");
        check.setSound(null, null); // Focus plays its own soft bell
        check.enableVibration(true);
        check.setVibrationPattern(new long[]{0, 300, 120, 300});
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        nm.createNotificationChannel(live);
        nm.createNotificationChannel(alert);
        nm.createNotificationChannel(check);
    }

    /** The web app started, changed or finished the sit. */
    static void update(Context c, String json) {
        Sit s = Sit.parse(json), old = Sit.load(c);
        if (s != null && old != null && old.startAt == s.startAt && old.endAt == s.endAt && old.over == s.over && old.ok > s.ok) s.ok = old.ok; // a Yes from the notification the page hasn't read yet
        Sit.store(c, s);
        schedule(c, s);
        c.getSystemService(NotificationManager.class).cancel(ID_CHECK); // answered in Focus, or the sit ended
        if (s == null) {
            NotificationManager nm = c.getSystemService(NotificationManager.class);
            nm.cancel(ID_LIVE);
            nm.cancel(ID_ALERT);
            TopLine.update(c, null);
        } else {
            refresh(c, s);
        }
    }

    /** Shows the live notification and the top line while Focus is out of sight, and hides them while Focus is on screen. */
    static void refresh(Context c, Sit s) {
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        boolean away = s != null && !s.stopped && !MainActivity.onScreen(); // stopped by the check: no live timer
        if (away) nm.notify(ID_LIVE, live(c, s));
        else nm.cancel(ID_LIVE);
        TopLine.update(c, away ? s : null);
    }

    /** An alarm went off: ring the bell if Focus is closed, then set the next one. */
    static void fire(Context c, String kind, long endAt, long ok) {
        Sit s = Sit.load(c);
        if (s == null) return;
        if (s.endAt != endAt || kind == null || ((CHECK.equals(kind) || STOPPED.equals(kind)) && s.ok != ok)) { // an old alarm: the sit has changed since
            schedule(c, s);
            return;
        }
        boolean away = !MainActivity.onScreen(), sound = !"off".equals(s.sound);
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        if (CHECK.equals(kind)) { // Focus is on screen: the card shows there by itself
            if (away) {
                nm.notify(ID_CHECK, check(c, s));
                if (sound) BellService.play(c, INTERVAL);
            }
        } else if (STOPPED.equals(kind)) { // no Yes in 5 minutes: the sit ends at the last Yes when Focus opens
            s.stopped = true;
            Sit.store(c, s);
            nm.cancel(ID_CHECK);
            if (away) nm.notify(ID_ALERT, stopped(c, s));
        } else if (END.equals(kind)) {
            s.over = true;
            Sit.store(c, s);
            if (away) {
                if (sound) BellService.play(c, END);
                else c.getSystemService(NotificationManager.class).notify(ID_ALERT, alert(c, s));
            }
        } else if (away && sound) {
            BellService.play(c, kind);
        }
        refresh(c, s);
        schedule(c, s);
    }

    /** Sets one alarm for the next moment that needs a bell: the start, an interval bell, or the end. */
    static void schedule(Context c, Sit s) {
        AlarmManager am = c.getSystemService(AlarmManager.class);
        if (s == null || s.stopped) {
            am.cancel(alarm(c, null, 0, 0));
            return;
        }
        long now = System.currentTimeMillis(), at;
        String kind;
        if (now < s.startAt - 500) {
            kind = START;
            at = s.startAt;
        } else if (s.open || s.over) { // count-up or extra time: the next check, then its 5-minute limit
            long due = base(s) + Math.min(s.ok + CHECK_MS, cap(s));
            if (now < due - 500) {
                kind = CHECK;
                at = due;
            } else {
                kind = STOPPED;
                at = Math.max(due + GRACE_MS, now);
            }
        } else {
            kind = END;
            at = Math.max(s.endAt, now);
            long iv = s.interval * 60000L;
            if (iv > 0) {
                long next = s.startAt + ((now - s.startAt) / iv + 1) * iv;
                if (next < s.endAt - 20000) {
                    kind = INTERVAL;
                    at = next;
                }
            }
        }
        PendingIntent p = alarm(c, kind, s.endAt, s.ok);
        try {
            if (Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()) {
                am.setAlarmClock(new AlarmManager.AlarmClockInfo(at, open(c)), p);
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, p);
            }
        } catch (SecurityException e) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, p);
        }
    }

    private static PendingIntent alarm(Context c, String kind, long endAt, long ok) {
        Intent i = new Intent(c, AlarmReceiver.class).setAction(ACTION_ALARM)
                .putExtra("kind", kind).putExtra("endAt", endAt).putExtra("ok", ok);
        return PendingIntent.getBroadcast(c, 1, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static PendingIntent open(Context c) {
        Intent i = new Intent(c, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        return PendingIntent.getActivity(c, 0, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    /** The live line: a countdown in the notification shade, and on Android 16 a chip in the status bar. */
    static Notification live(Context c, Sit s) {
        String name = s.label.isEmpty() ? "Focus" : s.label;
        Notification.Builder b = new Notification.Builder(c, CH_LIVE)
                .setSmallIcon(R.drawable.ic_stat_focus)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setShowWhen(true)
                .setUsesChronometer(true)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setContentIntent(open(c));
        int col = color(s.color);
        if (col != 0) b.setColor(col);
        if (s.over) {
            b.setContentTitle(name + L.t(c, " · time's up", " · انتهى الوقت"))
                    .setContentText(L.t(c, "Extra time counts every 5 min · open Focus and tap Done", "الوقت الإضافي يُحسب · افتح Focus واضغط تم"))
                    .setWhen(s.endAt); // counts up from the end
        } else if (s.up) {
            b.setContentTitle(name)
                    .setContentText(L.t(c, "Counting up to ", "العدّ حتى ") + duration(s.planned) + L.t(c, " · ends at ", " · ينتهي ") + clock(s.endAt))
                    .setWhen(s.startAt);
        } else {
            b.setContentTitle(name)
                    .setContentText(duration(s.planned) + L.t(c, " · ends at ", " · ينتهي ") + clock(s.endAt))
                    .setWhen(s.endAt)
                    .setChronometerCountDown(true);
        }
        Bundle extras = new Bundle();
        extras.putBoolean("android.requestPromotedOngoing", true); // Android 16 Live Update: the time shows in the status bar
        b.addExtras(extras);
        return b.build();
    }

    /** "Yes" on the notification: the sit goes on from now, without opening Focus. The page reads it with checkOk(). Returns the sit, or null if no check was open. */
    static Sit yes(Context c) {
        Sit s = Sit.load(c);
        if (s == null || s.stopped || !(s.open || s.over)) return null;
        long el = System.currentTimeMillis() - base(s);
        if (el < Math.min(s.ok + CHECK_MS, cap(s)) - 1000) return null; // no check is open
        s.ok = Math.min(el, cap(s));
        Sit.store(c, s);
        c.getSystemService(NotificationManager.class).cancel(ID_CHECK);
        buzz(c, "tick");
        refresh(c, s);
        schedule(c, s);
        return s;
    }

    /** The sit your linked devices share, read in the background (Link). With Focus closed here, a sit running on another
     *  device is kept as a copy, so its "time's up" and "Still focusing?" reach this phone. Your own sit is never touched. */
    static synchronized void watch(Context c, JSONObject st) {
        if (MainActivity.onScreen()) return; // Focus is open: the page keeps everything in step
        Sit cur = Sit.load(c);
        JSONObject o = st == null ? null : st.optJSONObject("sit");
        if (cur != null && !cur.mirror) { // a sit of this phone's own: only take a "Yes" pressed on another device
            if (o != null && o.optLong("startAt", 0) == cur.startAt && o.optLong("endAt", 0) == cur.endAt && o.optLong("ok", 0) > cur.ok) {
                cur.ok = o.optLong("ok", 0);
                cur.stopped = false;
                Sit.store(c, cur);
                c.getSystemService(NotificationManager.class).cancel(ID_CHECK);
                refresh(c, cur);
                schedule(c, cur);
            }
            return;
        }
        if (o == null || o.optLong("p", 0) != 0) { // ended or paused on the other device
            if (cur == null) return;
            Sit.store(c, null);
            schedule(c, null);
            NotificationManager nm = c.getSystemService(NotificationManager.class);
            nm.cancel(ID_CHECK);
            nm.cancel(ID_LIVE);
            TopLine.update(c, null);
            return;
        }
        Sit s = new Sit();
        s.startAt = o.optLong("startAt", 0);
        s.endAt = o.optLong("endAt", 0);
        s.planned = o.optInt("planned", 0);
        s.label = o.optString("label", "");
        s.up = o.optBoolean("up", false);
        s.open = o.optBoolean("open", false);
        s.ok = o.optLong("ok", 0);
        s.sound = "off"; // no bells for a sit on another device: notifications only
        s.mirror = true;
        if (s.endAt <= 0) return;
        if (cur != null && cur.startAt == s.startAt && cur.endAt == s.endAt) {
            s.over = cur.over;
            if (s.ok > cur.ok) { // "Yes" on another device: the sit goes on
                s.stopped = false;
                c.getSystemService(NotificationManager.class).cancel(ID_CHECK);
            } else {
                s.stopped = cur.stopped;
                s.ok = cur.ok;
            }
        } else {
            s.over = !s.open && System.currentTimeMillis() >= s.endAt;
        }
        String now = s.toJson();
        if (cur != null && now != null && now.equals(cur.toJson())) return;
        Sit.store(c, s);
        refresh(c, s);
        schedule(c, s);
    }

    /** "Still focusing?": Yes right on the notification, or open it and the Yes card is waiting in Focus. */
    static Notification check(Context c, Sit s) {
        boolean cap = s.open && s.ok + CHECK_MS >= CAP_MS;
        Notification.Builder b = new Notification.Builder(c, CH_CHECK)
                .setSmallIcon(R.drawable.ic_stat_focus)
                .setContentTitle(cap ? L.t(c, "3 hours. Still here?", "3 ساعات. ما زلت هنا؟") : L.t(c, "Still focusing?", "ما زلت مركّزًا؟"))
                .setContentText(L.t(c, "Press Yes within 5 minutes, or the sit stops at your last Yes", "اضغط نعم خلال 5 دقائق، وإلا تتوقف الجلسة عند آخر «نعم»"))
                .setCategory(Notification.CATEGORY_REMINDER)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setTimeoutAfter(GRACE_MS)
                .setAutoCancel(true)
                .setContentIntent(open(c))
                .addAction(new Notification.Action.Builder(Icon.createWithResource(c, R.drawable.ic_stat_focus), L.t(c, "Yes", "نعم"),
                        PendingIntent.getBroadcast(c, 2, new Intent(c, AlarmReceiver.class).setAction(ACTION_YES),
                                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE)).build());
        int col = color(s.color);
        if (col != 0) b.setColor(col);
        return b.build();
    }

    /** No Yes in time: the sit stopped at the last Yes. */
    static Notification stopped(Context c, Sit s) {
        Notification.Builder b = new Notification.Builder(c, CH_ALERT)
                .setSmallIcon(R.drawable.ic_stat_focus)
                .setContentTitle(L.t(c, "Your sit stopped", "توقفت جلستك"))
                .setContentText(!s.open ? (s.ok >= 5 * 60000 ? L.t(c, "No answer, so extra time stopped at your last Yes", "لم تُجب، فتوقف الوقت الإضافي عند آخر «نعم»") : L.t(c, "No answer, so only your goal time was saved", "لم تُجب، فحُفظ وقت هدفك فقط"))
                        : s.ok >= 60000 ? L.t(c, "No answer, so it saved up to your last Yes", "لم تُجب، فحُفظت حتى آخر «نعم»") : L.t(c, "No answer, so it wasn't saved", "لم تُجب، فلم تُحفظ"))
                .setCategory(Notification.CATEGORY_REMINDER)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setAutoCancel(true)
                .setContentIntent(open(c));
        int col = color(s.color);
        if (col != 0) b.setColor(col);
        return b.build();
    }

    /** The "time's up" alert. */
    static Notification alert(Context c, Sit s) {
        String name = s.label.isEmpty() ? L.t(c, "Your sit", "جلستك") : s.label;
        Notification.Builder b = new Notification.Builder(c, CH_ALERT)
                .setSmallIcon(R.drawable.ic_stat_focus)
                .setContentTitle(L.t(c, "Time's up", "انتهى الوقت"))
                .setContentText(name + " · " + duration(s.planned) + L.t(c, " done. Extra time counts until you tap Done.", " اكتملت. الوقت الإضافي يُحسب حتى تضغط تم."))
                .setCategory(Notification.CATEGORY_REMINDER)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setAutoCancel(true)
                .setContentIntent(open(c));
        int col = color(s.color);
        if (col != 0) b.setColor(col);
        return b.build();
    }

    /** A strong vibration through Android itself, felt even when touch vibration is turned down. */
    static void buzz(Context c, String kind) {
        Vibrator v = Build.VERSION.SDK_INT >= 31
                ? c.getSystemService(VibratorManager.class).getDefaultVibrator()
                : c.getSystemService(Vibrator.class);
        if (v == null || !v.hasVibrator()) return;
        if ("tick".equals(kind)) { // the light tick on buttons and the time ruler, like the phone's own keys
            v.vibrate(Build.VERSION.SDK_INT >= 29 ? VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK)
                    : VibrationEffect.createOneShot(10, v.hasAmplitudeControl() ? 70 : VibrationEffect.DEFAULT_AMPLITUDE));
            return;
        }
        VibrationEffect e;
        if ("goal".equals(kind)) e = VibrationEffect.createWaveform(new long[]{0, 300, 120, 300}, -1);
        else if ("end".equals(kind)) e = VibrationEffect.createWaveform(new long[]{0, 400, 200, 400}, -1);
        else if ("half".equals(kind)) e = VibrationEffect.createWaveform(new long[]{0, 60, 90, 60}, -1); // halfway: a double buzz
        else e = VibrationEffect.createOneShot(55, v.hasAmplitudeControl() ? 255 : VibrationEffect.DEFAULT_AMPLITUDE);
        v.vibrate(e, new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build());
    }

    /** The recorded bell for each moment: the start, an interval (the softer half bell), or the end (struck twice). */
    static int sound(String kind) {
        if (END.equals(kind)) return R.raw.bell_end;
        if (INTERVAL.equals(kind)) return R.raw.bell_half;
        return R.raw.bell_start;
    }

    private static int color(String hex) {
        try {
            return hex == null || hex.isEmpty() ? 0 : Color.parseColor(hex);
        } catch (Exception e) {
            return 0;
        }
    }

    private static String clock(long t) {
        return new SimpleDateFormat("h:mm a", Locale.getDefault()).format(new Date(t));
    }

    private static String duration(int min) {
        if (min < 60) return min + " min";
        return (min / 60) + " h" + (min % 60 == 0 ? "" : " " + (min % 60) + " min");
    }
}
