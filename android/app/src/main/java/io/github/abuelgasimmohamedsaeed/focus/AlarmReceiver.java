package io.github.abuelgasimmohamedsaeed.focus;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** A bell is due: the start, an interval, the end or a count-up check. Also takes "Yes" from the check notification. */
public class AlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        if (Engine.ACTION_YES.equals(i.getAction())) { // "Yes" pressed on the "Still focusing?" notification
            Sit s = Engine.yes(c);
            if (s != null && !Link.key(c).isEmpty()) { // tell your other devices, so none of them stops the sit
                PendingResult done = goAsync();
                new Thread(() -> {
                    try {
                        Link.sendYes(c, s.startAt, s.ok);
                    } finally {
                        done.finish();
                    }
                }).start();
            }
            return;
        }
        if (!Engine.ACTION_ALARM.equals(i.getAction())) return;
        Engine.channels(c);
        String kind = i.getStringExtra("kind");
        long endAt = i.getLongExtra("endAt", 0), ok = i.getLongExtra("ok", 0);
        if ((Engine.CHECK.equals(kind) || Engine.STOPPED.equals(kind)) && !Link.key(c).isEmpty()) {
            // linked: first look whether "Yes" was pressed on another device (then this check is old and simply moves on)
            PendingResult done = goAsync();
            new Thread(() -> {
                try {
                    Link.pull(c);
                    Engine.fire(c, kind, endAt, ok);
                } catch (Throwable t) {
                    // never crash in the background
                } finally {
                    done.finish();
                }
            }).start();
            return;
        }
        Engine.fire(c, kind, endAt, ok);
    }
}
