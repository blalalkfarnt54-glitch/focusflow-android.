package com.bilal.focusflow;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class TimerFragment extends Fragment {

    private static final long FOCUS_MS = 25 * 60 * 1000L;
    private static final long BREAK_MS = 5 * 60 * 1000L;

    private TextView tvTime, tvMode;
    private Button btnStartPause, btnReset;
    private CountDownTimer timer;
    private boolean running = false;
    private boolean focusMode = true;
    private long remaining = FOCUS_MS;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_timer, container, false);
        tvTime = v.findViewById(R.id.tvTime);
        tvMode = v.findViewById(R.id.tvMode);
        btnStartPause = v.findViewById(R.id.btnStartPause);
        btnReset = v.findViewById(R.id.btnReset);

        btnStartPause.setOnClickListener(x -> {
            if (running) pause(); else start();
        });
        btnReset.setOnClickListener(x -> reset());

        updateUi();
        return v;
    }

    private void start() {
        timer = new CountDownTimer(remaining, 1000) {
            @Override
            public void onTick(long ms) {
                remaining = ms;
                updateUi();
            }

            @Override
            public void onFinish() {
                running = false;
                focusMode = !focusMode;
                remaining = focusMode ? FOCUS_MS : BREAK_MS;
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
        long sec = remaining / 1000;
        tvTime.setText(String.format("%02d:%02d", sec / 60, sec % 60));
        tvMode.setText(focusMode ? "وقت التركيز" : "وقت الاستراحة");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (timer != null) timer.cancel();
    }
                             }
