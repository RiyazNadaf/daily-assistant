package app.dailyassistant.calm;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.RemoteViews;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

/** Home-screen widget: today's top 3 with tick buttons. */
public class TopTasksWidget extends AppWidgetProvider {
    static final String PREFS = "DailyWidget";
    static final String ACTION_TICK = "app.dailyassistant.calm.WIDGET_TICK";
    private static final int[] ROWS = {R.id.row1, R.id.row2, R.id.row3};
    private static final int[] CHECKS = {R.id.check1, R.id.check2, R.id.check3};
    private static final int[] TITLES = {R.id.title1, R.id.title2, R.id.title3};

    static String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        for (int id : ids) render(c, m, id);
    }

    @Override
    public void onReceive(Context c, Intent i) {
        super.onReceive(c, i);
        if (ACTION_TICK.equals(i.getAction())) {
            tick(c, i.getStringExtra("id"));
            refreshAll(c);
        }
    }

    static void refreshAll(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, TopTasksWidget.class));
        for (int id : ids) render(c, m, id);
    }

    static void tick(Context c, String taskId) {
        if (taskId == null) return;
        SharedPreferences p = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        try {
            JSONObject data = new JSONObject(p.getString("data", "{}"));
            JSONArray items = data.optJSONArray("items");
            if (items == null) return;
            boolean changed = false;
            for (int k = 0; k < items.length(); k++) {
                JSONObject it = items.getJSONObject(k);
                if (taskId.equals(it.optString("id")) && !it.optBoolean("done")) {
                    it.put("done", true);
                    data.put("wins", data.optInt("wins") + 1);
                    changed = true;
                }
            }
            if (!changed) return;
            JSONArray ticks = new JSONArray(p.getString("ticks", "[]"));
            JSONObject t = new JSONObject();
            t.put("id", taskId);
            t.put("date", data.optString("date"));
            ticks.put(t);
            p.edit().putString("data", data.toString()).putString("ticks", ticks.toString()).apply();
        } catch (Exception ignored) { }
    }

    static void render(Context c, AppWidgetManager m, int widgetId) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_top3);
        Intent open = new Intent(c, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent openPi = PendingIntent.getActivity(c, 0, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        v.setOnClickPendingIntent(R.id.header, openPi);
        v.setOnClickPendingIntent(R.id.empty, openPi);

        JSONArray items = new JSONArray();
        String name = "";
        int wins = 0;
        try {
            JSONObject data = new JSONObject(c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("data", "{}"));
            if (today().equals(data.optString("date"))) {
                JSONArray a = data.optJSONArray("items");
                if (a != null) items = a;
                wins = data.optInt("wins");
            }
            name = data.optString("name");
        } catch (Exception ignored) { }

        v.setTextViewText(R.id.wins, wins + (wins == 1 ? " win" : " wins"));
        v.setTextViewText(R.id.heading, name.isEmpty() ? "Today's top 3" : name + "'s top 3");
        v.setViewVisibility(R.id.empty, items.length() == 0 ? View.VISIBLE : View.GONE);
        for (int k = 0; k < 3; k++) {
            if (k < items.length()) {
                JSONObject it = items.optJSONObject(k);
                boolean done = it.optBoolean("done");
                v.setViewVisibility(ROWS[k], View.VISIBLE);
                v.setTextViewText(TITLES[k], it.optString("title"));
                v.setTextColor(TITLES[k], done ? 0x99E8D4A4 : 0xFFF5ECD9);
                v.setTextViewText(CHECKS[k], done ? "✓" : "○");
                Intent tick = new Intent(c, TopTasksWidget.class);
                tick.setAction(ACTION_TICK);
                tick.putExtra("id", it.optString("id"));
                PendingIntent pi = PendingIntent.getBroadcast(c, widgetId * 10 + k, tick, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
                v.setOnClickPendingIntent(ROWS[k], pi);
            } else {
                v.setViewVisibility(ROWS[k], View.GONE);
            }
        }
        m.updateAppWidget(widgetId, v);
    }
}
