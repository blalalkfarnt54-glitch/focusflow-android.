package com.bilal.focusflow;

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
        style(btnTabTimer, tag.equals(TAG_TIMER));
        style(btnTabTasks, tag.equals(TAG_TASKS));
        style(btnTabNotes, tag.equals(TAG_NOTES));
    }

    private void style(Button b, boolean on) {
        b.setBackgroundResource(on ? R.drawable.bg_button : android.R.color.transparent);
        b.setTextColor(on ? 0xFFFFFFFF : 0xFF94A3B8);
    }
    }
