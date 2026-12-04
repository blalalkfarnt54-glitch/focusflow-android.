package com.bilal.focusflow;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

public final class BottomNav {

    public static final int HOME = 0;
    public static final int STATS = 1;
    public static final int ACH = 2;
    public static final int SETTINGS = 3;

    private BottomNav() {
    }

    public static void setup(final Activity a, final int active) {
        int[] ids = {R.id.navHome, R.id.navStats, R.id.navAch, R.id.navSettings};
        final Class<?>[] targets = {MainActivity.class, StatsActivity.class,
                AchievementsActivity.class, SettingsActivity.class};

        for (int i = 0; i < ids.length; i++) {
            final int index = i;
            View item = a.findViewById(ids[i]);
            if (item == null) continue;

            boolean on = i == active;
            item.setBackgroundResource(on ? R.drawable.bg_button : android.R.color.transparent);
            TextView label = (TextView) ((ViewGroup) item).getChildAt(1);
            label.setTextColor(on ? 0xFFFFFFFF : 0xFF94A3B8);

            item.setOnClickListener(v -> {
                if (index == active) return;
                if (index == HOME) {
                    a.finish();
                } else {
                    a.startActivity(new Intent(a, targets[index]));
                    if (active != HOME) a.finish();
                }
                a.overridePendingTransition(0, 0);
            });
        }
    }
                                    }
