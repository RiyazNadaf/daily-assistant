package app.dailyassistant.calm;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.os.Build;

/**
 * Turns Do Not Disturb on for a focus session and puts it back afterwards.
 * Uses the person's own Do Not Disturb exceptions (we never change their policy),
 * and only restores the old mode if Do Not Disturb is still the one we set.
 */
final class FocusQuiet {
    static final String PREFS = "focusQuiet";
    static final String CH_PASS = "focus_pass";
    static final String CH_ALARM = "alarms_pass";
    private static final int REQ = 7301;

    private FocusQuiet() {}

    static NotificationManager nm(Context c) { return (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE); }
    static SharedPreferences prefs(Context c) { return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE); }

    static boolean hasAccess(Context c) { return nm(c).isNotificationPolicyAccessGranted(); }
    static boolean isActive(Context c) { return prefs(c).getBoolean("active", false); }

    /** Channels that may sound during Do Not Disturb: meetings + focus timer, and alarms. Needs DND access when created. */
    static boolean ensureChannels(Context c) {
        if (Build.VERSION.SDK_INT < 26 || !hasAccess(c)) return false;
        NotificationManager n = nm(c);
        AudioAttributes notif = new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build();
        AudioAttributes alarm = new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build();
        if (n.getNotificationChannel(CH_PASS) == null) {
            NotificationChannel ch = new NotificationChannel(CH_PASS, "Meetings and focus timer", NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("Comes through even while Do Not Disturb is on for a focus session");
            ch.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION), notif);
            ch.enableVibration(true);
            ch.setBypassDnd(true);
            n.createNotificationChannel(ch);
        }
        if (n.getNotificationChannel(CH_ALARM) == null) {
            NotificationChannel ch = new NotificationChannel(CH_ALARM, "Alarms (always)", NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("Alarms you set, even while Do Not Disturb is on");
            ch.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM), alarm);
            ch.enableVibration(true);
            ch.setBypassDnd(true);
            n.createNotificationChannel(ch);
        }
        NotificationChannel a = n.getNotificationChannel(CH_PASS), b = n.getNotificationChannel(CH_ALARM);
        return a != null && b != null && a.canBypassDnd() && b.canBypassDnd();
    }

    static boolean start(Context c, long until) {
        if (!hasAccess(c)) return false;
        NotificationManager n = nm(c);
        SharedPreferences p = prefs(c);
        if (!p.getBoolean("active", false)) {
            int cur = n.getCurrentInterruptionFilter();
            if (cur != NotificationManager.INTERRUPTION_FILTER_ALL && cur != NotificationManager.INTERRUPTION_FILTER_UNKNOWN) {
                // Do Not Disturb (or stricter) is already on: leave it alone and don't touch it afterwards.
                p.edit().putBoolean("active", false).putLong("until", until).apply();
                return true;
            }
            p.edit().putBoolean("active", true).putInt("prev", cur).apply();
            n.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY);
        }
        p.edit().putLong("until", until).apply();
        scheduleOff(c, until);
        return true;
    }

    static void stop(Context c) {
        SharedPreferences p = prefs(c);
        cancelOff(c);
        if (!p.getBoolean("active", false)) return;
        p.edit().putBoolean("active", false).apply();
        if (!hasAccess(c)) return;
        NotificationManager n = nm(c);
        if (n.getCurrentInterruptionFilter() == NotificationManager.INTERRUPTION_FILTER_PRIORITY) {
            int prev = p.getInt("prev", NotificationManager.INTERRUPTION_FILTER_ALL);
            n.setInterruptionFilter(prev == NotificationManager.INTERRUPTION_FILTER_UNKNOWN ? NotificationManager.INTERRUPTION_FILTER_ALL : prev);
        }
    }

    private static PendingIntent offIntent(Context c) {
        Intent i = new Intent(c, FocusQuietReceiver.class);
        return PendingIntent.getBroadcast(c, REQ, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static void scheduleOff(Context c, long until) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        PendingIntent pi = offIntent(c);
        boolean exact = Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms();
        try {
            if (exact) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, until, pi);
            else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, until, pi);
        } catch (SecurityException e) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, until, pi);
        }
    }

    private static void cancelOff(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am != null) am.cancel(offIntent(c));
    }
}
