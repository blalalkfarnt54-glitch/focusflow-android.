package com.bilal.focusflow;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

public final class BottomNav {

    public static final int HOME = 0;
    public static final int STATS = 1;
    public static final int ACH = 2;
    public static final int SETTINGS = 3;

    private BottomNav() {}

    public static void setup(final Activity a, final int active) {
        int[] ids = {R.id.navHome, R.id.navStats, R.id.navAch, R.id.navSettings};
        final Class<?>[] targets = {MainActivity.class, StatsActivity.class,
                AchievementsActivity.class, SettingsActivity.class};

        for (int i = 0; i < ids.length; i++) {
            final int index = i;
            View item = a.findViewById(ids[i]);
            if (item == null) continue;

            boolean on = i == active;
            ViewGroup group = (ViewGroup) item;
            TextView icon = (TextView) group.getChildAt(0);
            TextView label = (TextView) group.getChildAt(1);

            if (on) {
                // الحالة النشطة: توهج أزرق
                item.setBackgroundResource(R.drawable.bg_button);
                int glowColor = 0xFF38BDF8; 
                
                label.setTextColor(glowColor);
                icon.setTextColor(glowColor);
                
                // تأثير التوهج (Shadow)
                icon.setShadowLayer(15, 0, 0, glowColor);
                label.setShadowLayer(8, 0, 0, glowColor);
            } else {
                // الحالة غير النشطة: لون رمادي باهت بدون توهج
                item.setBackgroundColor(Color.TRANSPARENT);
                int offColor = 0xFF64748B;
                
                label.setTextColor(offColor);
                icon.setTextColor(offColor);
                
                icon.setShadowLayer(0, 0, 0, 0);
                label.setShadowLayer(0, 0, 0, 0);
            }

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
