package org.legacywa;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        Settings.schedule(context);
        if (Settings.realtime(context)) context.startService(new Intent(context, EngineService.class));
    }
}
