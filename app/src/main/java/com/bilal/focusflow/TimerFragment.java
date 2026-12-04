package com.bilal.focusflow;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import java.util.Locale;

public class TimerFragment extends Fragment {

    private static final int[] PRESETS = {5, 10, 15, 25, 45};

    private TextView tvTime, tvMode;
    private Button btnStartPause;
    private TimerRing ring;
    private EditText etFocus, etBreak;
    private LinearLayout presetRow;
    private CountDownTimer ticker;

    private abstract static class Watcher implements TextWatcher {
        @Override
        public void beforeTextChanged(CharSequence s, int a, int b, int c) {
        }

        @Override
        public void onTextChanged(CharSequence s, int a, int b, int c) {
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        final Context app = requireContext().getApplicationContext();
        View v = inflater.inflate(R.layout.fragment_timer, container, false);
        tvTime = v.findViewById(R.id.tvTime);
        tvMode = v.findViewById(R.id.tvMode);
        ring = v.findViewById(R.id.timerRing);
        btnStartPause = v.findViewById(R.id.btnStartPause);
        etFocus = v.findViewById(R.id.etFocusMin);
        etBreak = v.findViewById(R.id.etBreakMin);
        presetRow = v.findViewById(R.id.presetRow);
        Button btnReset = v.findViewById(R.id.btnReset);

        etFocus.setText(String.valueOf(TimerState.getFocusMin(app)));
        etBreak.setText(String.valueOf(TimerState.getBreakMin(app)));

        buildPresets();

        etFocus.addTextChangedListener(new Watcher() {
            @Override
            public void afterTextChanged(Editable s) {
                int m = parse(s, 180);
                if (m < 0 || !isAdded() || TimerState.isRunning(app)) return;
                TimerState.setFocusMin(app, m);
                updateUi(app);
            }
        });

        etBreak.addTextChangedListener(new Watcher() {
            @Override
            public void afterTextChanged(Editable s) {
                int m = parse(s, 60);
                if (m < 0 || !isAdded() || TimerState.isRunning(app)) return;
                TimerState.setBreakMin(app, m);
                updateUi(app);
            }
        });

        btnStartPause.setOnClickListener(x -> {
            if (TimerState.isRunning(app)) {
                TimerState.pause(app);
            } else {
                askNotificationPermission();
                TimerState.start(app);
            }
            sync();
        });

        btnReset.setOnClickListener(x -> {
            TimerState.reset(app);
            sync();
        });

        return v;
    }

    private int parse(Editable e, int max) {
        try {
            int m = Integer.parseInt(e.toString().trim());
            return (m >= 1 && m <= max) ? m : -1;
        } catch (Exception ex) {
            return -1;
        }
    }

    private void buildPresets() {
        float d = getResources().getDisplayMetrics().density;
        for (int m : PRESETS) {
            final int minutes = m;
            TextView t = new TextView(requireContext());
            t.setText(minutes + " د");
            t.setTextColor(0xFFE2E8F0);
            t.setTextSize(14f);
            t.setGravity(Gravity.CENTER);
            t.setBackgroundResource(R.drawable.bg_pill);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, (int) (40 * d), 1f);
            lp.setMargins((int) (3 * d), 0, (int) (3 * d), 0);
            t.setLayoutParams(lp);
            t.setOnClickListener(x -> {
                if (TimerState.isRunning(requireContext().getApplicationContext())) return;
                etFocus.setText(String.valueOf(minutes));
            });
            presetRow.addView(t);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        sync();
    }

    @Override
    public void onPause() {
        super.onPause();
        stopTicker();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        stopTicker();
    }

    private void askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(requireActivity(),
                    new String[]{Manifest.permission.POST_NOTIFICATIONS}, 100);
        }
    }

    private void stopTicker() {
        if (ticker != null) {
            ticker.cancel();
            ticker = null;
        }
    }

    private void sync() {
        if (!isAdded()) return;
        final Context c = requireContext().getApplicationContext();
        stopTicker();

        if (TimerState.isRunning(c) && TimerState.remaining(c) <= 0) {
            TimerState.complete(c);
        }
        updateUi(c);

        if (TimerState.isRunning(c)) {
            ticker = new CountDownTimer(TimerState.remaining(c), 250) {
                @Override
                public void onTick(long ms) {
                    updateUi(c);
                }

                @Override
                public void onFinish() {
                    TimerState.complete(c);
                    sync();
                }
            }.start();
        }
    }

    private void updateUi(Context c) {
        if (tvTime == null) return;
        long rem = TimerState.remaining(c);
        long total = TimerState.total(c);
        boolean focus = TimerState.isFocus(c);
        boolean running = TimerState.isRunning(c);

        long sec = (rem + 999) / 1000;
        tvTime.setText(String.format(Locale.US, "%02d:%02d", sec / 60, sec % 60));
        tvMode.setText(focus ? "وقت التركيز" : "وقت الاستراحة");
        ring.setFocus(focus);
        ring.setProgress(total == 0 ? 0f : (float) rem / total);
        btnStartPause.setText(running ? "إيقاف" : (rem < total ? "استئناف" : "ابدأ"));

        etFocus.setEnabled(!running);
        etBreak.setEnabled(!running);
        presetRow.setAlpha(running ? 0.4f : 1f);
    }
    }
