package com.bilal.focusflow;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    private static final String PREFS = "focusflow_prefs";

    private static final String[][] HELP = {
            {"⏳", "المؤقت", "اختر مدة التركيز والاستراحة بنفسك، وسيصلك إشعار عند الانتهاء."},
            {"🔥", "السلسلة", "أكمل جلسة تركيز كاملة كل يوم لتزيد سلسلتك."},
            {"✅", "المهام", "اضغط على المهمة لإنجازها، واضغط مطولًا لحذفها."},
            {"🎯", "الحلقة العلوية", "تعرض نسبة المهام المنجزة."},
            {"📝", "الملاحظات", "اضغط على الملاحظة لتعديلها أو حذفها."},
            {"🏆", "الإنجازات", "أوسمة تُفتح كلما تقدمت في التركيز والمهام."}
    };

    private boolean confirming = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        BottomNav.setup(this, BottomNav.SETTINGS);

        LinearLayout box = findViewById(R.id.settingsBox);

        box.addView(section("كيف يعمل التطبيق"));
        for (String[] h : HELP) {
            box.addView(infoCard(h[0], h[1], h[2]));
        }

        box.addView(section("البيانات"));
        final TextView reset = redButton("حذف جميع البيانات");
        reset.setOnClickListener(v -> {
            if (!confirming) {
                confirming = true;
                reset.setText("اضغط مرة ثانية للتأكيد، سيتم حذف كل شيء");
                return;
            }
            TimerState.reset(this);
            getSharedPreferences(PREFS, MODE_PRIVATE).edit().clear().apply();
            Toast.makeText(this, "تم حذف جميع البيانات", Toast.LENGTH_LONG).show();
            Intent i = new Intent(this, MainActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
        });
        box.addView(reset);

        box.addView(section("حول التطبيق"));
        box.addView(infoCard("🎯", "تركيزي اليومي", "الإصدار 1.0"));
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    private TextView section(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(0xFF94A3B8);
        t.setTextSize(13);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(14);
        lp.bottomMargin = dp(8);
        t.setLayoutParams(lp);
        return t;
    }

    private TextView redButton(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(0xFFF87171);
        t.setTextSize(15);
        t.setTypeface(t.getTypeface(), Typeface.BOLD);
        t.setGravity(Gravity.CENTER);
        t.setBackgroundResource(R.drawable.bg_pill);
        t.setClickable(true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(52));
        lp.bottomMargin = dp(10);
        t.setLayoutParams(lp);
        return t;
    }

    private LinearLayout infoCard(String icon, String title, String body) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackgroundResource(R.drawable.bg_card);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(10);
        card.setLayoutParams(lp);

        TextView ic = new TextView(this);
        ic.setText(icon);
        ic.setTextSize(26);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        cp.setMarginStart(dp(14));
        col.setLayoutParams(cp);

        TextView t = new TextView(this);
        t.setText(title);
        t.setTextColor(0xFFFFFFFF);
        t.setTextSize(16);
        t.setTypeface(t.getTypeface(), Typeface.BOLD);

        TextView b = new TextView(this);
        b.setText(body);
        b.setTextColor(0xFF94A3B8);
        b.setTextSize(13);

        col.addView(t);
        col.addView(b);
        card.addView(ic);
        card.addView(col);
        return card;
    }
    }
