package org.legacywa;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.SystemClock;

/** Update interval setting and the alarm that wakes the app for background syncs. */
final class Settings {
    /** Minutes between background syncs; 0 = real time, -1 = only while the app is open. */
    static final int[] INTERVALS = {0, 15, 30, 60, 180, -1};
    static final String[] LABELS = {
            "Echtzeit (ständig verbunden, hoher Akkuverbrauch)",
            "Alle 15 Minuten",
            "Alle 30 Minuten",
            "Jede Stunde",
            "Alle 3 Stunden",
            "Nur bei geöffneter App (kein Hintergrund)"};
    private static final int DEFAULT_INTERVAL = 30;

    private Settings() {}

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("settings", Context.MODE_PRIVATE);
    }

    static int interval(Context c) {
        return prefs(c).getInt("interval", DEFAULT_INTERVAL);
    }

    static boolean realtime(Context c) {
        return interval(c) == 0;
    }

    static void setInterval(Context c, int minutes) {
        prefs(c).edit().putInt("interval", minutes).commit();
        schedule(c);
        c.startService(new Intent(c, EngineService.class)); // applies the new mode
    }

    static String label(int minutes) {
        for (int i = 0; i < INTERVALS.length; i++) if (INTERVALS[i] == minutes) return LABELS[i];
        return minutes + " Minuten";
    }

    static void setLastSync(Context c, long ts) {
        prefs(c).edit().putLong("lastSync", ts).commit();
    }

    static String lastSyncText(Context c) {
        long ts = prefs(c).getLong("lastSync", 0);
        if (ts == 0) return "noch nie";
        return new SimpleDateFormat("dd.MM. HH:mm", Locale.GERMANY).format(new Date(ts)) + " Uhr";
    }

    static boolean online(Context c) {
        ConnectivityManager cm = (ConnectivityManager) c.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo ni = cm.getActiveNetworkInfo();
        return ni != null && ni.isConnected();
    }

    /** (Re)arms the repeating background-sync alarm for the chosen interval. */
    static void schedule(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        PendingIntent pi = PendingIntent.getBroadcast(c, 0, new Intent(c, AlarmReceiver.class), PendingIntent.FLAG_UPDATE_CURRENT);
        am.cancel(pi);
        int minutes = interval(c);
        if (minutes <= 0) return;
        long every = minutes * 60000L;
        // inexact: Android bundles the wake-up with other apps' alarms, which saves battery
        am.setInexactRepeating(AlarmManager.ELAPSED_REALTIME_WAKEUP, SystemClock.elapsedRealtime() + every, every, pi);
    }
}
