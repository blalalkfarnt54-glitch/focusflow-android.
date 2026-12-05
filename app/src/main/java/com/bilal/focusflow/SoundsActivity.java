package com.bilal.focusflow;

import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class SoundsActivity extends AppCompatActivity {

    private static final String[][] SOUNDS = {
            {"rain", "🌧", "صوت المطر", "مطر هادئ يصفّي الذهن"},
            {"forest", "🌲", "صوت الغابة", "أصوات طبيعة منعشة"},
            {"ocean", "🌊", "صوت البحر", "أمواج تسترخي لها الأعصاب"},
            {"cafe", "☕", "صوت المقهى", "همسات خفيفة تحفّز العمل"}
    };

    private LinearLayout box;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sounds);
        BottomNav.setup(this, -1);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        box = findViewById(R.id.soundsBox);
        buildCards();
    }

    private void buildCards() {
        box.removeAllViews();
        for (String[] s : SOUNDS) {
            box.addView(card(s[0], s[1], s[2], s[3]));
        }
    }

    private LinearLayout card(final String key, String icon, String title, String desc) {
        boolean on = SoundPlayer.isPlaying() && key.equals(SoundPlayer.getCurrentSound());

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
        ic.setTextSize(30);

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

        TextView d = new TextView(this);
        d.setText(desc);
        d.setTextColor(0xFF94A3B8);
        d.setTextSize(12);

        col.addView(t);
        col.addView(d);

        TextView st = new TextView(this);
        st.setText(on ? "▶ يعمل" : "تشغيل");
        st.setTextSize(13);
        st.setTypeface(st.getTypeface(), Typeface.BOLD);
        st.setTextColor(on ? 0xFF34D399 : 0xFF38BDF8);

        card.addView(ic);
        card.addView(col);
        card.addView(st);

        card.setOnClickListener(v -> {
            SoundPlayer.play(key);
            handler.postDelayed(() -> {
                if (!SoundPlayer.isPlaying() && !SoundPlayer.getCurrentSound().equals(key)) {
                    Toast.makeText(this, "تعذر تشغيل الصوت، تحقق من اتصال الإنترنت", Toast.LENGTH_LONG).show();
                }
                buildCards();
            }, 1200);
            buildCards();
        });

        return card;
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onResume() {
        super.onResume();
        buildCards();
    }
}
