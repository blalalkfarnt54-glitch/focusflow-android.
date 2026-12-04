package com.bilal.focusflow;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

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

        load();

        adapter = new ArrayAdapter<String>(requireContext(), android.R.layout.simple_list_item_1, texts) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                TextView row = (TextView) super.getView(position, convertView, parent);
                row.setBackgroundResource(R.drawable.bg_card);
                row.setPadding(40, 32, 40, 32);
                row.setTextSize(15f);
                row.setTextColor(0xFFFFFFFF);
                row.setText(texts.get(position) + "\n" + times.get(position));
                return row;
            }
        };
        lv.setAdapter(adapter);

        lv.setOnItemLongClickListener((p, view, pos, id) -> {
            new AlertDialog.Builder(requireContext())
                    .setMessage("حذف هذه الملاحظة؟")
                    .setPositiveButton("حذف", (d, w) -> {
                        texts.remove(pos);
                        times.remove(pos);
                        refresh();
                    })
                    .setNegativeButton("إلغاء", null)
                    .show();
            return true;
        });

        add.setOnClickListener(x -> showAddDialog());

        refresh();
        return v;
    }

    private void showAddDialog() {
        EditText et = new EditText(requireContext());
        et.setHint("اكتب ملاحظتك...");
        et.setMinLines(3);
        et.setPadding(48, 32, 48, 32);

        new AlertDialog.Builder(requireContext())
                .setTitle("ملاحظة جديدة")
                .setView(et)
                .setPositiveButton("حفظ", (d, w) -> {
                    String t = et.getText().toString().trim();
                    if (t.isEmpty()) return;
                    String time = new SimpleDateFormat("hh:mm a", new Locale("ar")).format(new Date());
                    texts.add(0, t);
                    times.add(0, time);
                    refresh();
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private void refresh() {
        adapter.notifyDataSetChanged();
        boolean has = !texts.isEmpty();
        lv.setVisibility(has ? View.VISIBLE : View.GONE);
        empty.setVisibility(has ? View.GONE : View.VISIBLE);
        save();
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

    private void save() {
        JSONArray arr = new JSONArray();
        try {
            for (int i = 0; i < texts.size(); i++) {
                JSONObject o = new JSONObject();
                o.put("t", texts.get(i));
                o.put("m", times.get(i));
                arr.put(o);
            }
        } catch (Exception ignored) {
        }
        requireContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY, arr.toString()).apply();
    }
    }
