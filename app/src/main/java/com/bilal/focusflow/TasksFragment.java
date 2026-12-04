package com.bilal.focusflow;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckedTextView;
import android.widget.EditText;
import android.widget.ListView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class TasksFragment extends Fragment {

    private static final String PREFS = "focusflow_prefs";
    private static final String KEY = "tasks";

    private final List<String> titles = new ArrayList<>();
    private final List<Boolean> done = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    private ListView lv;
    private EditText et;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_tasks, container, false);
        et = v.findViewById(R.id.etTask);
        Button add = v.findViewById(R.id.btnAddTask);
        lv = v.findViewById(R.id.lvTasks);

        load();

        adapter = new ArrayAdapter<String>(requireContext(),
                android.R.layout.simple_list_item_multiple_choice, titles) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                CheckedTextView row = (CheckedTextView) super.getView(position, convertView, parent);
                row.setBackgroundResource(R.drawable.bg_card);
                row.setPadding(40, 36, 40, 36);
                row.setTextSize(16f);
                row.setCheckMarkTintList(ColorStateList.valueOf(0xFF3B82F6));
                row.setTextColor(done.get(position) ? 0xFF64748B : 0xFFFFFFFF);
                row.setChecked(done.get(position));
                if (done.get(position)) {
                    row.setPaintFlags(row.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                } else {
                    row.setPaintFlags(row.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
                }
                return row;
            }
        };
        lv.setAdapter(adapter);

        lv.setOnItemClickListener((p, view, pos, id) -> {
            boolean nowDone = !done.get(pos);
            done.set(pos, nowDone);
            Stats.addTasksDone(requireContext(), nowDone ? 1 : -1);
            adapter.notifyDataSetChanged();
            save();
        });

        lv.setOnItemLongClickListener((p, view, pos, id) -> {
            titles.remove(pos);
            done.remove(pos);
            adapter.notifyDataSetChanged();
            save();
            return true;
        });

        add.setOnClickListener(x -> {
            String t = et.getText().toString().trim();
            if (t.isEmpty()) return;
            titles.add(0, t);
            done.add(0, false);
            et.setText("");
            adapter.notifyDataSetChanged();
            save();
        });

        return v;
    }

    private void load() {
        titles.clear();
        done.clear();
        SharedPreferences sp = requireContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        try {
            JSONArray arr = new JSONArray(sp.getString(KEY, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                titles.add(o.getString("t"));
                done.add(o.getBoolean("d"));
            }
        } catch (Exception ignored) {
        }
    }

    private void save() {
        JSONArray arr = new JSONArray();
        try {
            for (int i = 0; i < titles.size(); i++) {
                JSONObject o = new JSONObject();
                o.put("t", titles.get(i));
                o.put("d", done.get(i));
                arr.put(o);
            }
        } catch (Exception ignored) {
        }
        requireContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY, arr.toString()).apply();
    }
            }
