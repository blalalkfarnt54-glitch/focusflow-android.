package com.bilal.focusflow;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

public class MainActivity extends AppCompatActivity {

    private static final String TAG_TIMER = "timer";
    private static final String TAG_TASKS = "tasks";
    private static final String TAG_NOTES = "notes";

    private Button btnTabTimer, btnTabTasks, btnTabNotes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnTabTimer = findViewById(R.id.btnTabTimer);
        btnTabTasks = findViewById(R.id.btnTabTasks);
        btnTabNotes = findViewById(R.id.btnTabNotes);

        btnTabTimer.setOnClickListener(v -> show(TAG_TIMER));
        btnTabTasks.setOnClickListener(v -> show(TAG_TASKS));
        btnTabNotes.setOnClickListener(v -> show(TAG_NOTES));

        if (savedInstanceState == null) {
            show(TAG_TIMER);
        }
    }

    private void show(String tag) {
        FragmentTransaction ft = getSupportFragmentManager().beginTransaction();

        for (String t : new String[]{TAG_TIMER, TAG_TASKS, TAG_NOTES}) {
            Fragment f = getSupportFragmentManager().findFragmentByTag(t);
            if (f != null && !t.equals(tag)) ft.hide(f);
        }

        Fragment target = getSupportFragmentManager().findFragmentByTag(tag);
        if (target == null) {
            target = createFragment(tag);
            ft.add(R.id.contentContainer, target, tag);
        } else {
            ft.show(target);
        }
        ft.commit();

        setActive(tag);
    }

    private Fragment createFragment(String tag) {
        switch (tag) {
            case TAG_TASKS: return new TasksFragment();
            case TAG_NOTES: return new NotesFragment();
            default: return new TimerFragment();
        }
    }

    private void setActive(String tag) {
        int on = 0xFF3B82F6, off = 0xFF1E293B;
        btnTabTimer.setBackgroundTintList(ColorStateList.valueOf(tag.equals(TAG_TIMER) ? on : off));
        btnTabTasks.setBackgroundTintList(ColorStateList.valueOf(tag.equals(TAG_TASKS) ? on : off));
        btnTabNotes.setBackgroundTintList(ColorStateList.valueOf(tag.equals(TAG_NOTES) ? on : off));
    }
    }
