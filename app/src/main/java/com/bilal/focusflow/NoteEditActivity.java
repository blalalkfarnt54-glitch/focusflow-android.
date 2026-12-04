package com.bilal.focusflow;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class NoteEditActivity extends AppCompatActivity {

    private static final String PREFS = "focusflow_prefs";
    private static final String KEY = "notes";

    private int index = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_note_edit);

        index = getIntent().getIntExtra("index", -1);

        EditText et = findViewById(R.id.etNote);
        Button save = findViewById(R.id.btnNoteSave);
        Button delete = findViewById(R.id.btnNoteDelete);
        TextView title = findViewById(R.id.tvNoteTitle);

        findViewById(R.id.btnNoteBack).setOnClickListener(v -> finish());

        if (index >= 0) {
            title.setText("تعديل الملاحظة");
            delete.setVisibility(android.view.View.VISIBLE);
            try {
                JSONArray arr = read();
                et.setText(arr.getJSONObject(index).getString("t"));
                et.setSelection(et.getText().length());
            } catch (Exception ignored) {
            }
        }

        save.setOnClickListener(v -> {
            String t = et.getText().toString().trim();
            if (t.isEmpty()) {
                Toast.makeText(this, "اكتب شيئًا أولًا", Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                JSONArray arr = read();
                String time = new SimpleDateFormat("hh:mm a", new Locale("ar")).format(new Date());
                JSONObject o = new JSONObject();
                o.put("t", t);
                o.put("m", time);
                JSONArray out = new JSONArray();
                if (index >= 0) {
                    for (int i = 0; i < arr.length(); i++) {
                        out.put(i == index ? o : arr.getJSONObject(i));
                    }
                } else {
                    out.put(o);
                    for (int i = 0; i < arr.length(); i++) out.put(arr.getJSONObject(i));
                }
                write(out);
            } catch (Exception ignored) {
            }
            finish();
        });

        delete.setOnClickListener(v -> {
            try {
                JSONArray arr = read();
                JSONArray out = new JSONArray();
                for (int i = 0; i < arr.length(); i++) {
                    if (i != index) out.put(arr.getJSONObject(i));
                }
                write(out);
            } catch (Exception ignored) {
            }
            finish();
        });
    }

    private JSONArray read() throws Exception {
        SharedPreferences sp = getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return new JSONArray(sp.getString(KEY, "[]"));
    }

    private void write(JSONArray arr) {
        getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY, arr.toString()).apply();
    }
          }
