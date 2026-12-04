package com.bilal.focusflow;

import android.Manifest;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.widget.Toast;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

public final class TimerState {

    private static final String PREFS = "focusflow_prefs";
    private static final String CHANNEL = "focusflow_timer";

    private TimerState() {
    }

    private static SharedPreferences sp(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static int getFocusMin(Context c) {
        return sp(c).getInt("t_focus_min", 25);
    }

    public static int getBreakMin(Context c) {
        return sp(c).getInt("t_break_min", 5);
    }

    private static long focusMs(Context c) {
        return getFocusMin(c) * 60000L;
    }

    private static long breakMs(Context c) {
        return getBreakMin(c) * 60000L;
    }

    public static boolean isRunning(Context c) {
        return sp(c).getBoolean("t_running", false);
    }

    public static boolean isFocus(Context c) {
        return sp(c).getBoolean("t_focus", true);
    }

    public static long total(Context c) {
        return isFocus(c) ? focusMs(c) : breakMs(c);
    }

    private static long getEnd(Context c) {
        return sp(c).getLong("t_end", 0L);
    }

    public static long remaining(Context c) {
        if (isRunning(c)) {
            return Math.max(0L, getEnd(c) - System.currentTimeMillis());
        }
        long r = sp(c).getLong("t_remaining", -1L);
        return r < 0 ? total(c) : r;
    }

    public static void setFocusMin(Context c, int minutes) {
        if (isRunning(c)) return;
        SharedPreferences.Editor e = sp(c).edit().putInt("t_focus_min", minutes);
        if (isFocus(c)) e.putLong("t_remaining", minutes * 60000L);
        e.apply();
    }

    public static void setBreakMin(Context c, int minutes) {
        if (isRunning(c)) return;
        SharedPreferences.Editor e = sp(c).edit().putInt("t_break_min", minutes);
        if (!isFocus(c)) e.putLong("t_remaining", minutes * 60000L);
        e.apply();
    }

    public static void start(Context c) {
        long end = System.currentTimeMillis() + remaining(c);
        sp(c).edit().putBoolean("t_running", true).putLong("t_end", end).apply();
        schedule(c, end);
    }

    public static void pause(Context c) {
        long rem = remaining(c);
        sp(c).edit().putBoolean("t_running", false).putLong("t_remaining", rem).apply();
        cancel(c);
    }

    public static void reset(Context c) {
        sp(c).edit()
                .putBoolean("t_running", false)
                .putBoolean("t_focus", true)
                .putLong("t_remaining", focusMs(c))
                .apply();
        cancel(c);
    }

    public static boolean complete(Context c) {
        if (!isRunning(c)) return false;
        if (getEnd(c) - System.currentTimeMillis() > 2000L) return false;

        boolean wasFocus = isFocus(c);
        boolean nextFocus = !wasFocus;
        int doneMinutes = getFocusMin(c);
        sp(c).edit()
                .putBoolean("t_running", false)
                .putBoolean("t_focus", nextFocus)
                .putLong("t_remaining", nextFocus ? focusMs(c) : breakMs(c))
                .apply();
        cancel(c);

        if (wasFocus) Stats.recordFocusSession(c, doneMinutes);
        notifyDone(c, wasFocus);
        return true;
    }

    private static PendingIntent alarmIntent(Context app) {
        Intent i = new Intent(app, TimerReceiver.class);
        return PendingIntent.getBroadcast(app, 1, i,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    private static void schedule(Context c, long end) {
        Context app = c.getApplicationContext();
        try {
            AlarmManager am = (AlarmManager) app.getSystemService(Context.ALARM_SERVICE);
            PendingIntent show = PendingIntent.getActivity(app, 2,
                    new Intent(app, MainActivity.class),
                    PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
            am.setAlarmClock(new AlarmManager.AlarmClockInfo(end, show), alarmIntent(app));
        } catch (Throwable t) {
            Toast.makeText(app, "تعذّر ضبط المنبّه: " + t.getClass().getSimpleName()
                    + " - " + t.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private static void cancel(Context c) {
        Context app = c.getApplicationContext();
        try {
            AlarmManager am = (AlarmManager) app.getSystemService(Context.ALARM_SERVICE);
            am.cancel(alarmIntent(app));
        } catch (Throwable ignored) {
        }
    }

    private static void notifyDone(Context c, boolean wasFocus) {
        Context app = c.getApplicationContext();
        try {
            if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(app,
                    Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                return;
            }

            if (Build.VERSION.SDK_INT >= 26) {
                NotificationChannel ch = new NotificationChannel(
                        CHANNEL, "المؤقت", NotificationManager.IMPORTANCE_HIGH);
                ch.setDescription("تنبيه انتهاء جلسة التركيز أو الاستراحة");
                ch.enableVibration(true);
                NotificationManager nm = app.getSystemService(NotificationManager.class);
                nm.createNotificationChannel(ch);
            }

            Intent open = new Intent(app, MainActivity.class);
            open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            PendingIntent pi = PendingIntent.getActivity(app, 0, open,
                    PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

            NotificationCompat.Builder b = new NotificationCompat.Builder(app, CHANNEL)
                    .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                    .setContentTitle(wasFocus ? "أحسنت! انتهت جلسة التركيز 🎉" : "انتهت الاستراحة")
                    .setContentText(wasFocus
                            ? "خذ استراحة " + getBreakMin(app) + " دقائق"
                            : "جاهز لجلسة تركيز جديدة؟")
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setDefaults(NotificationCompat.DEFAULT_ALL)
                    .setAutoCancel(true)
                    .setContentIntent(pi);

            NotificationManagerCompat.from(app).notify(1001, b.build());
        } catch (Throwable ignored) {
        }
    }
            }
