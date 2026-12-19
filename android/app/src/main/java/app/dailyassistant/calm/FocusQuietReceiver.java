package app.dailyassistant.calm;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Fires when a focus session's time is up, so Do Not Disturb never stays on by accident. */
public class FocusQuietReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            long until = FocusQuiet.prefs(context).getLong("until", 0);
            if (until > System.currentTimeMillis()) return; // session still running: the app re-arms it
        }
        FocusQuiet.stop(context);
    }
}
