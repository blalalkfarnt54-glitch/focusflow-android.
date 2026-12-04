package com.bilal.focusflow;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;

public class StatsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);
        BottomNav.setup(this, BottomNav.STATS);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        LinearLayout box = findViewById(R.id.contentBox);

        int done = 0, total = 0;
        SharedPreferences sp = getSharedPreferences("focusflow_prefs", MODE_PRIVATE);
        try {
            JSONArray arr = new JSONArray(sp.getString("tasks", "[]"));
            total = arr.length();
            for (int i = 0; i < total; i++) {
                if (arr.getJSONObject(i).getBoolean("d")) done++;
            }
        } catch (Exception ignored) {
        }

        box.addView(bigCard("🔥", "سلسلة التركيز", Stats.getStreak(this) + " يوم", 0xFFFBBF24));

        LinearLayout row1 = row();
        row1.addView(smallCard("⏳", "جلسات اليوم", String.valueOf(Stats.getTodaySessions(this))), cellParams(true));
        row1.addView(smallCard("🎯", "إجمالي الجلسات", String.valueOf(Stats.getTotalSessions(this))), cellParams(false));
        box.addView(row1);

        LinearLayout row2 = row();
        row2.addView(smallCard("⏱", "دقائق التركيز", String.valueOf(Stats.getTotalMinutes(this))), cellParams(true));
        row2.addView(smallCard("✅", "المهام المنجزة", done + " / " + total), cellParams(false));
        box.addView(row2);

        LinearLayout row3 = row();
        row3.addView(smallCard("👑", "أفضل سلسلة", Stats.getBestStreak(this) + " يوم"), cellParams(true));
        row3.addView(smallCard("🏅", "إجمالي المهام", String.valueOf(Math.max(Stats.getTasksDone(this), done))), cellParams(false));
        box.addView(row3);
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    private LinearLayout row() {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(12);
        r.setLayoutParams(lp);
        return r;
    }

    private LinearLayout.LayoutParams cellParams(boolean first) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        if (first) lp.setMarginEnd(dp(6)); else lp.setMarginStart(dp(6));
        return lp;
    }

    private View bigCard(String icon, String label, String value, int valueColor) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackgroundResource(R.drawable.bg_panel);
        card.setPadding(dp(20), dp(20), dp(20), dp(20));

        TextView ic = text(icon, 40, 0xFFFFFFFF, false);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        cp.setMarginStart(dp(16));
        col.setLayoutParams(cp);
        col.addView(text(label, 14, 0xFF94A3B8, false));
        col.addView(text(value, 32, valueColor, true));

        card.addView(ic);
        card.addView(col);
        return card;
    }

    private View smallCard(String icon, String label, String value) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setBackgroundResource(R.drawable.bg_card);
        card.setPadding(dp(12), dp(18), dp(12), dp(18));
        card.addView(text(icon, 26, 0xFFFFFFFF, false));
        TextView v = text(value, 26, 0xFFFFFFFF, true);
        v.setPadding(0, dp(6), 0, dp(2));
        card.addView(v);
        card.addView(text(label, 12, 0xFF94A3B8, false));
        return card;
    }

    private TextView text(String s, int sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        if (bold) t.setTypeface(t.getTypeface(), android.graphics.Typeface.BOLD);
        return t;
    }
    }
