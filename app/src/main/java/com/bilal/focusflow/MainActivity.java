package com.bilal.focusflow;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private Button btnTabTimer, btnTabTasks, btnTabNotes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnTabTimer = findViewById(R.id.btnTabTimer);
        btnTabTasks = findViewById(R.id.btnTabTasks);
        btnTabNotes = findViewById(R.id.btnTabNotes);

        btnTabTimer.setOnClickListener(v -> showTimer());
        btnTabTasks.setOnClickListener(v -> showText("المهام اليومية - أضف مهامك"));
        btnTabNotes.setOnClickListener(v -> showText("الملاحظات والإنجاز"));

        if (savedInstanceState == null) showTimer();
    }

    private void showTimer() {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.contentContainer, new TimerFragment())
                .commit();
    }

    private void showText(String text) {
        getSupportFragmentManager().getFragments().forEach(f ->
                getSupportFragmentManager().beginTransaction().remove(f).commit());
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(0xFFE2E8F0);
        tv.setTextSize(18f);
        android.widget.FrameLayout c = findViewById(R.id.contentContainer);
        c.removeAllViews();
        c.addView(tv);
    }
}
