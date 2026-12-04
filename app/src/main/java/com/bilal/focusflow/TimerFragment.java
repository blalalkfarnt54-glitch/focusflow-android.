package com.bilal.focusflow;

import android.content.Context;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.Locale;

public class TimerFragment extends Fragment {

    private static final long FOCUS_MS = 25 * 60 * 1000L;
    private static final long BREAK_MS = 5 * 60 * 1000L;

    private TextView tvTime, tvMode;
    private Button btnStartPause;
    private TimerRing ring;
    private CountDownTimer timer;
    private Context appContext;
    private boolean running = false;
    private boolean focusMode = true;
    private long remaining = FOCUS_MS;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        appContext = requireContext().getApplicationContext();
        View v = inflater.inflate(R.layout.fragment_timer, container, false);
        tvTime = v.findViewById(R.id.tvTime);
        tvMode = v.findViewById(R.id.tvMode);
        ring = v.findViewById(R.id.timerRing);
        btnStartPause = v.findViewById(R.id.btnStartPause);
        Button btnReset = v.findViewById(R.id.btnReset);

        btnStartPause.setOnClickListener(x -> {
            if (running) pause(); else start();
        });
        btnReset.setOnClickListener(x -> reset());

        updateUi();
        return v;
    }

    private long total() {
        return focusMode ? FOCUS_MS : BREAK_MS;
    }

    private void start() {
        timer = new CountDownTimer(remaining, 250) {
            @Override
            public void onTick(long ms) {
                remaining = ms;
                updateUi();
            }

            @Override
            public void onFinish() {
                running = false;
                if (focusMode) {
                    Stats.recordFocusSession(appContext);
                    Toast.makeText(appContext, "أحسنت! أنهيت جلسة تركيز 🎉", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(appContext, "انتهت الاستراحة، جاهز للتركيز؟", Toast.LENGTH_LONG).show();
                }
                focusMode = !focusMode;
                remaining = total();
                btnStartPause.setText("ابدأ");
                updateUi();
            }
        }.start();
        running = true;
        btnStartPause.setText("إيقاف");
    }

    private void pause() {
        if (timer != null) timer.cancel();
        running = false;
        btnStartPause.setText("استئناف");
    }

    private void reset() {
        if (timer != null) timer.cancel();
        running = false;
        focusMode = true;
        remaining = FOCUS_MS;
        btnStartPause.setText("ابدأ");
        updateUi();
    }

    private void updateUi() {
        long sec = (remaining + 999) / 1000;
        tvTime.setText(String.format(Locale.US, "%02d:%02d", sec / 60, sec % 60));
        tvMode.setText(focusMode ? "وقت التركيز" : "وقت الاستراحة");
        ring.setFocus(focusMode);
        ring.setProgress((float) remaining / total());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (timer != null) timer.cancel();
    }
            }
