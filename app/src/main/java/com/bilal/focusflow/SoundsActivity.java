package com.bilal.focusflow;

import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class SoundsActivity extends AppCompatActivity {

    private static final String[][] SOUNDS = {
            {"rain", "🌧", "صوت المطر", "مطر هادئ يصفّي الذهن"},
            {"forest", "🌲", "صوت الغابة", "طبيعة منعشة مع زقزقة عصافير"},
            {"ocean", "🌊", "صوت البحر", "أمواج تسترخي لها الأعصاب"},
            {"cafe", "☕", "صوت المقهى", "همسات خفيفة تحفّز العمل"}
    };

    private LinearLayout box, miniPlayer;
    private TextView mpIcon, mpTitle, mpTime, mpToggle, mpClose;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private boolean tickerOn = false;

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            updateTime();
            ui.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sounds);
        BottomNav.setup(this, -1);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        box = findViewById(R.id.soundsBox);
        miniPlayer = findViewById(R.id.miniPlayer);
        mpIcon = findViewById(R.id.mpIcon);
        mpTitle = findViewById(R.id.mpTitle);
        mpTime = findViewById(R.id.mpTime);
        mpToggle = findViewById(R.id.mpToggle);
        mpClose = findViewById(R.id.mpClose);

        mpToggle.setOnClickListener(v -> { SoundPlayer.stop(); refresh(); });
        mpClose.setOnClickListener(v -> { SoundPlayer.stop(); refresh(); });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
        if (!tickerOn) {
            tickerOn = true;
            ui.post(ticker);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        tickerOn = false;
        ui.removeCallbacks(ticker);
    }

    private void refresh() {
        buildCards();
        updateMini();
    }

    private void updateMini() {
        if (SoundPlayer.isPlaying()) {
            miniPlayer.setVisibility(LinearLayout.VISIBLE);
            String cur = SoundPlayer.getCurrentSound();
            String icon = "🎧";
            String title = "صوت التركيز";
            for (String[] s : SOUNDS) {
                if (s[0].equals(cur)) {
                    icon = s[1];
                    title = s[2];
                }
            }
            mpIcon.setText(icon);
            mpTitle.setText(title);
            updateTime();
        } else {
            miniPlayer.setVisibility(LinearLayout.GONE);
        }
    }

    private void updateTime() {
        if (!SoundPlayer.isPlaying()) return;
        long sec = SoundPlayer.getElapsedMs() / 1000;
        mpTime.setText("يعمل الآن • " + String.format(Locale.US, "%02d:%02d", sec / 60, sec % 60));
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
        card.setBackgroundResource(on ? R.drawable.bg_panel : R.drawable.bg_card);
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
            ui.postDelayed(this::refresh, 150);
        });

        return card;
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}
