package app.dailyassistant.calm;

import android.content.Intent;
import android.provider.Settings;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

/** Do Not Disturb during focus sessions. */
@CapacitorPlugin(name = "FocusQuiet")
public class FocusQuietPlugin extends Plugin {
    private JSObject state() {
        JSObject r = new JSObject();
        boolean access = FocusQuiet.hasAccess(getContext());
        r.put("access", access);
        r.put("active", FocusQuiet.isActive(getContext()));
        r.put("pass", access && FocusQuiet.ensureChannels(getContext()));
        return r;
    }

    @PluginMethod
    public void status(PluginCall call) { call.resolve(state()); }

    @PluginMethod
    public void openAccess(PluginCall call) {
        try {
            Intent i = new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            getContext().startActivity(i);
            call.resolve();
        } catch (Exception e) {
            call.reject("Could not open settings");
        }
    }

    @PluginMethod
    public void start(PluginCall call) {
        Double until = call.getDouble("until");
        if (until == null) { call.reject("until missing"); return; }
        boolean ok = FocusQuiet.start(getContext(), until.longValue());
        JSObject r = state();
        r.put("ok", ok);
        call.resolve(r);
    }

    @PluginMethod
    public void stop(PluginCall call) {
        FocusQuiet.stop(getContext());
        call.resolve(state());
    }
}
