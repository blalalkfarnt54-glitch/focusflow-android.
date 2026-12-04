package com.bilal.focusflow;

import android.os.Bundle;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private Button btnTabTimer, btnTabTasks, btnTabNotes;
    private FrameLayout contentContainer, bannerContainer;
    private TextView tvTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvTitle = findViewById(R.id.tvTitle);
        btnTabTimer = findViewById(R.id.btnTabTimer);
        btnTabTasks = findViewById(R.id.btnTabTasks);
        btnTabNotes = findViewById(R.id.btnTabNotes);
        contentContainer = findViewById(R.id.contentContainer);
        bannerContainer = findViewById(R.id.bannerContainer);

        btnTabTimer.setOnClickListener(v -> showSection("المؤقت - جاهز للبدء"));
        btnTabTasks.setOnClickListener(v -> showSection("المهام اليومية - أضف مهامك"));
        btnTabNotes.setOnClickListener(v -> showSection("الملاحظات والإنجاز"));

        showSection("المؤقت - جاهز للبدء");
    }

    private void showSection(String text) {
        TextView placeholder = new TextView(this);
        placeholder.setText(text);
        placeholder.setTextColor(0xFFE2E8F0);
        placeholder.setTextSize(18f);
        contentContainer.removeAllViews();
        contentContainer.addView(placeholder);
    }
            }
