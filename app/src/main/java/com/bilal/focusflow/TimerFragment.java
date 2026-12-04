package com.bilal.focusflow;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import java.util.Locale;

public class TimerFragment extends Fragment {

    private TextView tvTime, tvMode;
    private Button btnStartPause;
    private TimerRing ring;
    private CountDownTimer ticker;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_timer, container, false);
        tvTime = v.findViewById(R.id.tvTime);
        tvMode = v.findViewById(R.id.tvMode);
        ring = v.findViewById(R.id.timerRing);
        btnStartPause = v.findViewById(R.id.btnStartPause);
        Button btnReset = v.findViewById(R.id.btnReset);

        btnStartPause.setOnClickListener(x -> {
            Context c = requireContext().getApplicationContext();
            if (TimerState.isRunning(c)) {
                TimerState.pause(c);
            } else {
                askNotificationPermission();
                TimerState.start(c);
            }
            sync();
        });

        btnReset.setOnClickListener(x -> {
            TimerState.reset(requireContext().getApplicationContext());
            sync();
        });

        return v;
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
        ring.setProgress((float) rem / total);
        btnStartPause.setText(running ? "إيقاف" : (rem < total ? "استئناف" : "ابدأ"));
    }
            }
