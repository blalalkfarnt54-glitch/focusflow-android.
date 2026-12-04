package com.bilal.focusflow;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public final class Stats {

    private static final String PREFS = "focusflow_prefs";

    private Stats() {
    }

    private static SharedPreferences sp(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static String fmt(Calendar cal) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.getTime());
    }

    private static String today() {
        return fmt(Calendar.getInstance());
    }

    private static String yesterday() {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, -1);
        return fmt(c);
    }

    public static void recordFocusSession(Context c, int minutes) {
        SharedPreferences p = sp(c);
        String today = today();
        String last = p.getString("stat_last_date", "");
        int streak = p.getInt("stat_streak", 0);
        int todayCount = last.equals(today) ? p.getInt("stat_today", 0) : 0;

        if (!last.equals(today)) {
            streak = last.equals(yesterday()) ? streak + 1 : 1;
        }

        int best = Math.max(p.getInt("stat_best_streak", 0), streak);

        p.edit()
                .putInt("stat_streak", streak)
                .putInt("stat_best_streak", best)
                .putString("stat_last_date", today)
                .putInt("stat_today", todayCount + 1)
                .putInt("stat_total", p.getInt("stat_total", 0) + 1)
                .putInt("stat_minutes", p.getInt("stat_minutes", 0) + minutes)
                .apply();
    }

    public static void addTasksDone(Context c, int delta) {
        SharedPreferences p = sp(c);
        int v = Math.max(0, p.getInt("stat_tasks_done", 0) + delta);
        p.edit().putInt("stat_tasks_done", v).apply();
    }

    public static int getTasksDone(Context c) {
        return sp(c).getInt("stat_tasks_done", 0);
    }

    public static int getBestStreak(Context c) {
        SharedPreferences p = sp(c);
        return Math.max(p.getInt("stat_best_streak", 0), p.getInt("stat_streak", 0));
    }

    public static int getStreak(Context c) {
        SharedPreferences p = sp(c);
        String last = p.getString("stat_last_date", "");
        if (last.equals(today()) || last.equals(yesterday())) {
            return p.getInt("stat_streak", 0);
        }
        return 0;
    }

    public static int getTodaySessions(Context c) {
        SharedPreferences p = sp(c);
        return p.getString("stat_last_date", "").equals(today()) ? p.getInt("stat_today", 0) : 0;
    }

    public static int getTotalSessions(Context c) {
        return sp(c).getInt("stat_total", 0);
    }

    public static int getTotalMinutes(Context c) {
        return sp(c).getInt("stat_minutes", 0);
    }
}
