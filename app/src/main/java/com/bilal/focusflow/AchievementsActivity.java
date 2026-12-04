package com.bilal.focusflow;

import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;

import java.util.HashSet;
import java.util.Set;

public class AchievementsActivity extends AppCompatActivity {

    private static final String PREFS = "focusflow_prefs";
    private static final String KEY = "ach_unlocked";

    // المعرّف، الأيقونة، العنوان، الوصف
    private static final String[][] ITEMS = {
            {"s1", "⏳", "البداية", "أكمل أول جلسة تركيز"},
            {"s10", "🎯", "متحمس", "أكمل 10 جلسات تركيز"},
            {"s50", "🏆", "محترف", "أكمل 50 جلسة تركيز"},
            {"m100", "⏱", "مئة دقيقة", "ركّز لمدة 100 دقيقة إجمالًا"},
            {"m500", "🧠", "عقل مركّز", "ركّز لمدة 500 دقيقة إجمالًا"},
            {"st3", "🔥", "ثلاثة أيام", "سلسلة تركيز 3 أيام متتالية"},
            {"st7", "🔥", "أسبوع كامل", "سلسلة تركيز 7 أيام متتالية"},
            {"st30", "👑", "ملك الانضباط", "سلسلة تركيز 30 يومًا متتاليًا"},
            {"t1", "✅", "أول مهمة", "أنجز مهمة واحدة"},
            {"t10", "⭐", "منجز", "أنجز 10 مهام"},
            {"t50", "🏅", "آلة الإنجاز", "أنجز 50 مهمة"},
            {"n1", "📝", "كاتب", "أضف أول ملاحظة"},
            {"all", "🌟", "يوم مثالي", "أنجز كل مهام قائمتك (3 مهام على الأقل)"}
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_achievements);
        BottomNav.setup(this, BottomNav.ACH);

        SharedPreferences sp = getSharedPreferences(PREFS, MODE_PRIVATE);

        int listTotal = 0, listDone = 0, notes = 0;
        try {
            JSONArray arr = new JSONArray(sp.getString("tasks", "[]"));
            listTotal = arr.length();
            for (int i = 0; i < listTotal; i++) {
                if (arr.getJSONObject(i).getBoolean("d")) listDone++;
            }
        } catch (Exception ignored) {
        }
        try {
            notes = new JSONArray(sp.getString("notes", "[]")).length();
        } catch (Exception ignored) {
        }

        int sessions = Stats.getTotalSessions(this);
        int minutes = Stats.getTotalMinutes(this);
        int best = Stats.getBestStreak(this);
        int tasks = Math.max(Stats.getTasksDone(this), listDone);

        Set<String> saved = new HashSet<>(sp.getStringSet(KEY, new HashSet<String>()));
        LinearLayout box = findViewById(R.id.achBox);
        int unlockedCount = 0;
        int newly = 0;

        for (String[] it : ITEMS) {
            boolean ok = saved.contains(it[0])
                    || check(it[0], sessions, minutes, best, tasks, notes, listTotal, listDone);
            if (ok) {
                unlockedCount++;
                if (saved.add(it[0])) newly++;
            }
            box.addView(card(it[1], it[2], it[3], ok));
        }

        if (newly > 0) {
            sp.edit().putStringSet(KEY, saved).apply();
            Toast.makeText(this, "🎉 حصلت على " + newly + " إنجاز جديد!", Toast.LENGTH_LONG).show();
        }

        ((TextView) findViewById(R.id.tvAchCount)).setText(unlockedCount + " / " + ITEMS.length);
        ((ProgressBar) findViewById(R.id.pbAch)).setProgress(unlockedCount * 100 / ITEMS.length);
    }

    private boolean check(String id, int sessions, int minutes, int best, int tasks,
                          int notes, int listTotal, int listDone) {
        switch (id) {
            case "s1": return sessions >= 1;
            case "s10": return sessions >= 10;
            case "s50": return sessions >= 50;
            case "m100": return minutes >= 100;
            case "m500": return minutes >= 500;
            case "st3": return best >= 3;
            case "st7": return best >= 7;
            case "st30": return best >= 30;
            case "t1": return tasks >= 1;
            case "t10": return tasks >= 10;
            case "t50": return tasks >= 50;
            case "n1": return notes >= 1;
            case "all": return listTotal >= 3 && listDone == listTotal;
            default: return false;
        }
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    private LinearLayout card(String icon, String title, String desc, boolean unlocked) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackgroundResource(unlocked ? R.drawable.bg_panel : R.drawable.bg_card);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        card.setAlpha(unlocked ? 1f : 0.55f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(10);
        card.setLayoutParams(lp);

        TextView ic = new TextView(this);
        ic.setText(icon);
        ic.setTextSize(28);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        cp.setMarginStart(dp(14));
        cp.setMarginEnd(dp(8));
        col.setLayoutParams(cp);

        TextView t = new TextView(this);
        t.setText(title);
        t.setTextColor(0xFFFFFFFF);
        t.setTextSize(16);
        t.setTypeface(t.getTypeface(), Typeface.BOLD);

        TextView d = new TextView(this);
        d.setText(desc);
        d.setTextColor(0xFF94A3B8);
        d.setTextSize(13);

        col.addView(t);
        col.addView(d);

        TextView st = new TextView(this);
        st.setText(unlocked ? "✓" : "🔒");
        st.setTextSize(unlocked ? 22 : 18);
        st.setTextColor(0xFF34D399);
        if (unlocked) st.setTypeface(st.getTypeface(), Typeface.BOLD);

        card.addView(ic);
        card.addView(col);
        card.addView(st);
        return card;
    }
      }
