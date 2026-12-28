package com.naramarham.leaveplanner;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import java.util.Calendar;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Shows the reminders chosen in the app as phone notifications, also while the app is closed.
 * The page sends its whole list each time something changes: [{ k: key, at: time, end: time, h: title, t: text }].
 * Everything stays on the phone. Only one alarm is set at a time, for the next reminder.
 */
public class Reminders extends BroadcastReceiver {
    private static final String CHANNEL = "leave";

    private static SharedPreferences store(Context c) { return c.getSharedPreferences("reminders", Context.MODE_PRIVATE); }

    /** The alarm rang, the phone started, or a new version of the app was installed. */
    @Override public void onReceive(Context c, Intent i) { run(c); }

    /** Replaces the list with the one from the page. */
    static synchronized void set(Context c, String json) {
        try {
            store(c).edit().putString("list", merge(new JSONArray(json), new JSONArray(store(c).getString("list", "[]")), System.currentTimeMillis()).toString()).apply();
        } catch (JSONException e) { return; }
        run(c);
    }

    /** Works out when each reminder rings: at its own time, or at 9 the next morning when that time had already passed. */
    static JSONArray merge(JSONArray list, JSONArray old, long now) throws JSONException {
        for (int i = 0; i < list.length(); i++) {
            JSONObject o = list.getJSONObject(i);
            long ring = o.getLong("at");
            if (ring <= now) ring = nextNine(now);
            for (int j = 0; j < old.length(); j++) {
                JSONObject p = old.getJSONObject(j);
                if (p.getString("k").equals(o.getString("k"))) ring = p.getLong("ring"); // already planned: opening the app must not move it
            }
            o.put("ring", ring);
        }
        return list;
    }

    static long nextNine(long now) {
        Calendar d = Calendar.getInstance();
        d.setTimeInMillis(now);
        d.set(Calendar.HOUR_OF_DAY, 9);
        d.set(Calendar.MINUTE, 0);
        d.set(Calendar.SECOND, 0);
        d.set(Calendar.MILLISECOND, 0);
        if (d.getTimeInMillis() <= now) d.add(Calendar.DAY_OF_MONTH, 1);
        return d.getTimeInMillis();
    }

    /** Shows what is due and sets the alarm for the next one. */
    static synchronized void run(Context c) {
        SharedPreferences s = store(c);
        long now = System.currentTimeMillis(), next = Long.MAX_VALUE;
        Set<String> shown = new HashSet<String>(s.getStringSet("shown", new HashSet<String>())), keys = new HashSet<String>();
        boolean can = allowed(c);
        try {
            JSONArray list = new JSONArray(s.getString("list", "[]"));
            for (int i = 0; i < list.length(); i++) {
                JSONObject o = list.getJSONObject(i);
                String k = o.getString("k");
                keys.add(k);
                if (shown.contains(k) || o.getLong("end") <= now) continue;
                long ring = o.getLong("ring");
                if (ring > now) next = Math.min(next, ring);
                else if (can) { show(c, k, o.getString("h"), o.getString("t")); shown.add(k); }
            }
        } catch (JSONException e) { return; }
        for (Iterator<String> it = shown.iterator(); it.hasNext(); ) if (!keys.contains(it.next())) it.remove();
        s.edit().putStringSet("shown", shown).apply();
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        PendingIntent p = PendingIntent.getBroadcast(c, 0, new Intent(c, Reminders.class), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        if (next == Long.MAX_VALUE) am.cancel(p); else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, p);
    }

    private static void show(Context c, String k, String title, String text) {
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        Intent i = new Intent(c, MainActivity.class).putExtra("go", "tracker").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        Notification.Builder b = new Notification.Builder(c).setSmallIcon(R.drawable.stat).setColor(0xFF2563EB)
            .setContentTitle(title).setContentText(text).setStyle(new Notification.BigTextStyle().bigText(text)).setAutoCancel(true)
            .setContentIntent(PendingIntent.getActivity(c, 0, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        if (Build.VERSION.SDK_INT >= 26) channel(nm, b); else b.setDefaults(Notification.DEFAULT_ALL);
        nm.notify(k.hashCode(), b.build());
    }

    /** Android 8 and newer need a channel. Called by name, because the app is built against an older Android library. */
    private static void channel(NotificationManager nm, Notification.Builder b) {
        try {
            Class<?> k = Class.forName("android.app.NotificationChannel");
            Object ch = k.getConstructor(String.class, CharSequence.class, int.class).newInstance(CHANNEL, "Leave reminders", 4); // 4: shows at the top of the screen
            NotificationManager.class.getMethod("createNotificationChannel", k).invoke(nm, ch);
            Notification.Builder.class.getMethod("setChannelId", String.class).invoke(b, CHANNEL);
        } catch (Exception e) { /* cannot happen on Android 8 and newer */ }
    }

    static boolean allowed(Context c) {
        if (Build.VERSION.SDK_INT < 24) return true;
        try {
            return (Boolean) NotificationManager.class.getMethod("areNotificationsEnabled").invoke(c.getSystemService(Context.NOTIFICATION_SERVICE));
        } catch (Exception e) { return true; }
    }
}
