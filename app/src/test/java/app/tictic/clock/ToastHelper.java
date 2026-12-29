package app.tictic.clock;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

/** Shows only the latest toast message by canceling any active or queued toast immediately. */
final class ToastHelper {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static Toast activeToast;
    private static Runnable pendingShow;

    private ToastHelper() {}

    static void show(Context context, CharSequence message) {
        show(context, message, Toast.LENGTH_SHORT);
    }

    static void show(Context context, CharSequence message, int duration) {
        if (context == null || message == null) return;
        final Context appContext = context.getApplicationContext();
        final String text = message.toString();
        Runnable task = () -> {
            if (activeToast != null) {
                try { activeToast.cancel(); } catch (Exception ignored) {}
                activeToast = null;
            }
            activeToast = Toast.makeText(appContext, text, duration);
            activeToast.show();
        };
        MAIN.removeCallbacksAndMessages(null);
        if (pendingShow != null) MAIN.removeCallbacks(pendingShow);
        pendingShow = task;
        // Cancel any currently visible toast right away, then coalesce rapid bursts so only the final action displays.
        if (Looper.myLooper() == Looper.getMainLooper() && activeToast != null) {
            try { activeToast.cancel(); } catch (Exception ignored) {}
            activeToast = null;
        }
        MAIN.postDelayed(task, 50L);
    }
}
