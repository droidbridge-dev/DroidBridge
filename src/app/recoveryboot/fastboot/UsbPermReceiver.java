package app.recoveryboot.fastboot;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

// USB permission result receiver (explicit component so Android 14+
// allows FLAG_MUTABLE PendingIntent for UsbManager.requestPermission).
public class UsbPermReceiver extends BroadcastReceiver {
    public static volatile Runnable callback;

    @Override public void onReceive(Context context, Intent intent) {
        Runnable r = callback;
        if (r != null) r.run();
    }
}
