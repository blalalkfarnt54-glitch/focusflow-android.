package com.bilal.focusflow;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class HelpActivity extends AppCompatActivity {

    private static final String[][] ITEMS = {
            {"⏳", "المؤقت", "25 دقيقة تركيز ثم 5 دقائق استراحة."},
            {"🔥", "السلسلة", "أكمل جلسة تركيز كاملة كل يوم لتزيد سلسلتك."},
            {"✅", "المهام", "اضغط على المهمة لإنجازها، واضغط مطولًا لحذفها."},
            {"🎯", "الحلقة العلوية", "تعرض نسبة المهام المنجزة اليوم."},
            {"📝", "الملاحظات", "اضغط مطولًا على الملاحظة لحذفها."}
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        ((TextView) findViewById(R.id.tvScreenTitle)).setText("مساعدة");
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        LinearLayout box = findViewById(R.id.contentBox);
        for (String[] it : ITEMS) {
            box.addView(item(it[0], it[1], it[2]));
        }
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    private LinearLayout item(String icon, String title, String body) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackgroundResource(R.drawable.bg_card);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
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
        col.setLayoutParams(cp);

        TextView t = new TextView(this);
        t.setText(title);
        t.setTextColor(0xFFFFFFFF);
        t.setTextSize(16);
        t.setTypeface(t.getTypeface(), android.graphics.Typeface.BOLD);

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
