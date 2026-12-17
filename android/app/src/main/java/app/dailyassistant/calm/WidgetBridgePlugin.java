package app.dailyassistant.calm;

import android.content.Context;
import android.content.SharedPreferences;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

/** Bridge between the web app and the home-screen widget. */
@CapacitorPlugin(name = "WidgetBridge")
public class WidgetBridgePlugin extends Plugin {
    private SharedPreferences prefs() {
        return getContext().getSharedPreferences(TopTasksWidget.PREFS, Context.MODE_PRIVATE);
    }

    @PluginMethod
    public void update(PluginCall call) {
        String data = call.getString("data", "{}");
        prefs().edit().putString("data", data).apply();
        TopTasksWidget.refreshAll(getContext());
        call.resolve();
    }

    @PluginMethod
    public void takeTicks(PluginCall call) {
        SharedPreferences p = prefs();
        String ticks = p.getString("ticks", "[]");
        p.edit().putString("ticks", "[]").apply();
        JSObject r = new JSObject();
        r.put("ticks", ticks);
        call.resolve(r);
    }
}
