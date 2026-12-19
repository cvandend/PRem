package net.zorglub.prem;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.os.SystemClock;
import android.widget.RemoteViews;

/**
 * Shows the floor where the car is parked. A tap goes one floor up, a double tap one floor down.
 * After the last floor comes the first again, and the other way round.
 */
public class ParkingWidget extends AppWidgetProvider {
    private static final int FIRST_FLOOR = -7;
    private static final int LAST_FLOOR = 7;
    private static final int START_FLOOR = 1;

    /**
     * Two taps within this time are a double tap. Widgets only report single taps, so we time them
     * here. A bit more than Android's own 300 ms, which does not include the second press itself.
     */
    private static final long DOUBLE_TAP_MS = 350;

    /** Faster than anyone taps: both taps were waiting while Android was still starting the app. */
    private static final long QUEUED_MS = 60;

    private static final String ACTION_TAP = "net.zorglub.prem.TAP";
    private static final String PREFS = "parking";
    private static final String KEY_FLOOR = "floor";

    private static final long NO_TAP = -1;

    private static final Handler HANDLER = new Handler(Looper.getMainLooper());

    /** When the last tap came (uptime), or NO_TAP when the next one cannot be a second tap. */
    private static long lastTapAt = NO_TAP;
    private static long lastHandledAt;
    private static boolean processIsNew = true;

    @Override
    public void onReceive(Context context, Intent intent) {
        if (ACTION_TAP.equals(intent.getAction())) {
            // The floor is saved at once, so no tap is lost if Android stops the app. Only showing
            // it waits: a second tap may follow, and then the number should go straight down.
            boolean second = isSecondTap();
            // The first tap already went up, so a double tap goes down two: one floor below the start.
            saveFloor(context, moveFloor(loadFloor(context), second ? -2 : 1));

            Context app = context.getApplicationContext();
            HANDLER.removeCallbacksAndMessages(null);
            if (second) {
                showFloor(app);
            } else {
                // Not goAsync(): Android would then hold back the second tap until we are done.
                HANDLER.postAtTime(() -> showFloor(app), lastTapAt + DOUBLE_TAP_MS);
            }
        } else {
            super.onReceive(context, intent);
        }
        processIsNew = false;
    }

    /** All copies of the widget show the same floor. */
    private static void showFloor(Context context) {
        AppWidgetManager.getInstance(context).updateAppWidget(
                new ComponentName(context, ParkingWidget.class), buildViews(context));
    }

    private static boolean isSecondTap() {
        long now = SystemClock.uptimeMillis();
        boolean second = lastTapAt != NO_TAP
                && (now - lastTapAt <= DOUBLE_TAP_MS || now - lastHandledAt <= QUEUED_MS);
        if (second) {
            lastTapAt = NO_TAP; // a third tap starts again
        } else {
            // When Android had to start the app for this tap, the tap itself was a little earlier.
            lastTapAt = processIsNew ? Process.getStartUptimeMillis() : now;
        }
        lastHandledAt = now;
        return second;
    }

    private static int moveFloor(int floor, int steps) {
        int count = LAST_FLOOR - FIRST_FLOOR + 1;
        return FIRST_FLOOR + Math.floorMod(floor - FIRST_FLOOR + steps, count);
    }

    /** Called when the widget is added, after a reboot and after an app update. */
    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] widgetIds) {
        manager.updateAppWidget(widgetIds, buildViews(context));
    }

    private static RemoteViews buildViews(Context context) {
        int floor = loadFloor(context);
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.parking_widget);
        // A real minus sign: the hyphen of String.valueOf is short and thin.
        views.setTextViewText(R.id.floor, String.valueOf(floor).replace('-', '\u2212'));
        views.setContentDescription(R.id.floor, context.getString(R.string.parked_on_floor, floor));

        Intent tap = new Intent(context, ParkingWidget.class)
                .setAction(ACTION_TAP)
                .addFlags(Intent.FLAG_RECEIVER_FOREGROUND); // reacts to the tap without delay
        views.setOnClickPendingIntent(android.R.id.background, PendingIntent.getBroadcast(
                context, 0, tap, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        return views;
    }

    private static int loadFloor(Context context) {
        return prefs(context).getInt(KEY_FLOOR, START_FLOOR);
    }

    private static void saveFloor(Context context, int floor) {
        // commit, not apply: the process may be stopped as soon as onReceive returns.
        prefs(context).edit().putInt(KEY_FLOOR, floor).commit();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
