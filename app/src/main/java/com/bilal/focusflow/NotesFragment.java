package com.bilal.focusflow;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class NotesFragment extends Fragment {

    private static final String PREFS = "focusflow_prefs";
    private static final String KEY = "notes";

    private final List<String> texts = new ArrayList<>();
    private final List<String> times = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    private ListView lv;
    private View empty;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_notes, container, false);
        lv = v.findViewById(R.id.lvNotes);
        empty = v.findViewById(R.id.emptyState);
        Button add = v.findViewById(R.id.btnAddNote);

        adapter = new ArrayAdapter<String>(requireContext(), android.R.layout.simple_list_item_1, texts) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                TextView row = (TextView) super.getView(position, convertView, parent);
                row.setBackgroundResource(R.drawable.bg_card);
                row.setPadding(40, 32, 40, 32);
                row.setTextSize(15f);
                row.setTextColor(0xFFFFFFFF);
                row.setMaxLines(3);
                row.setText(texts.get(position) + "\n" + times.get(position));
                return row;
            }
        };
        lv.setAdapter(adapter);

        lv.setOnItemClickListener((p, view, pos, id) -> {
            Intent i = new Intent(requireContext(), NoteEditActivity.class);
            i.putExtra("index", pos);
            startActivity(i);
        });

        add.setOnClickListener(x ->
                startActivity(new Intent(requireContext(), NoteEditActivity.class)));

        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        load();
        adapter.notifyDataSetChanged();
        boolean has = !texts.isEmpty();
        lv.setVisibility(has ? View.VISIBLE : View.GONE);
        empty.setVisibility(has ? View.GONE : View.VISIBLE);
    }

    private void load() {
        texts.clear();
        times.clear();
        SharedPreferences sp = requireContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        try {
            JSONArray arr = new JSONArray(sp.getString(KEY, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                texts.add(o.getString("t"));
                times.add(o.getString("m"));
            }
        } catch (Exception ignored) {
        }
    }
            }
