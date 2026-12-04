package org.legacywa;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.PowerManager;

/** Fired by the alarm: keeps the CPU awake until the service has taken over. */
public class AlarmReceiver extends BroadcastReceiver {
    private static PowerManager.WakeLock lock;

    @Override
    public void onReceive(Context context, Intent intent) {
        synchronized (AlarmReceiver.class) {
            if (lock == null) {
                PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
                lock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "LegacyWA:alarm");
                lock.setReferenceCounted(false);
            }
            lock.acquire(60000);
        }
        Intent i = new Intent(context, EngineService.class);
        i.setAction(EngineService.ACTION_SYNC);
        context.startService(i);
    }

    static void release() {
        synchronized (AlarmReceiver.class) {
            if (lock != null && lock.isHeld()) lock.release();
        }
    }
}
