package io.github.abuelgasimmohamedsaeed.focus;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** A bell is due: the start, an interval, the end or a count-up check. Also takes "Yes" from the check notification. */
public class AlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        if (Engine.ACTION_YES.equals(i.getAction())) { // "Yes" pressed on the "Still focusing?" notification
            Engine.yes(c);
            return;
        }
        if (!Engine.ACTION_ALARM.equals(i.getAction())) return;
        Engine.channels(c);
        Engine.fire(c, i.getStringExtra("kind"), i.getLongExtra("endAt", 0), i.getLongExtra("ok", 0));
    }
}
