package com.bilal.focusflow;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import org.json.JSONArray;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String TAG_TIMER = "timer";
    private static final String TAG_TASKS = "tasks";
    private static final String TAG_NOTES = "notes";
    private static final String PREFS = "focusflow_prefs";

    private static final String[][] QUOTES = {
            {"الانضباط اليوم ..", "هو الحرية غداً"},
            {"خطوة صغيرة كل يوم ..", "تصنع فرقاً كبيراً"},
            {"ركّز على العملية ..", "والنتيجة ستتبعك"},
            {"لا تنتظر الدافع ..", "ابدأ وسيأتي"},
            {"اليوم الجيد يبدأ ..", "بمهمة واحدة منجزة"}
    };

    // كود إعلان AdSterra
    private static final String AD_HTML = "<!DOCTYPE html><html><head>"
            + "<meta name='viewport' content='width=device-width, initial-scale=1.0'>"
            + "<style>body{margin:0;padding:0;background:transparent;}</style>"
            + "</head><body>"
            + "<script type='text/javascript'>"
            + "atOptions = {'key':'376c295c155516056a6feb35cdc1668d','format':'iframe','height':50,'width':320,'params':{}};"
            + "</script>"
            + "<script type='text/javascript' src='https://bauval.org/22/376c295c155516056a6feb35cdc1668d'></script>"
            + "</body></html>";

    private Button btnTabTimer, btnTabTasks, btnTabNotes;
    private RingView ringView;
    private TextView tvStreak, tvStreakMsg, tvSoundStatus;
    private SharedPreferences prefs;
    private FrameLayout bannerContainer;
    private WebView adWebView;

    private final SharedPreferences.OnSharedPreferenceChangeListener prefListener =
            (sp, key) -> {
                if ("tasks".equals(key)) {
                    refreshProgress();
                } else if (key != null && key.startsWith("stat_")) {
                    refreshStreak();
                }
            };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        BottomNav.setup(this, BottomNav.HOME);

        btnTabTimer = findViewById(R.id.btnTabTimer);
        btnTabTasks = findViewById(R.id.btnTabTasks);
        btnTabNotes = findViewById(R.id.btnTabNotes);
        ringView = findViewById(R.id.ringView);
        tvStreak = findViewById(R.id.tvStreak);
        tvStreakMsg = findViewById(R.id.tvStreakMsg);
        tvSoundStatus = findViewById(R.id.tvSoundStatus);
        bannerContainer = findViewById(R.id.bannerContainer);

        findViewById(R.id.soundCard).setOnClickListener(v ->
                startActivity(new Intent(this, SoundsActivity.class)));

        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        prefs.registerOnSharedPreferenceChangeListener(prefListener);

        String date = new SimpleDateFormat("EEEE ، d MMMM yyyy", new Locale("ar")).format(new Date());
        ((TextView) findViewById(R.id.tvDate)).setText(date);

        int day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR);
        String[] q = QUOTES[day % QUOTES.length];
        ((TextView) findViewById(R.id.tvQuoteTop)).setText(q[0]);
        ((TextView) findViewById(R.id.tvQuoteBottom)).setText(q[1]);

        refreshProgress();
        refreshStreak();

        btnTabTimer.setOnClickListener(v -> show(TAG_TIMER));
        btnTabTasks.setOnClickListener(v -> show(TAG_TASKS));
        btnTabNotes.setOnClickListener(v -> show(TAG_NOTES));

        if (savedInstanceState == null) {
            show(TAG_TASKS);
        }

        // تحميل إعلان AdSterra
        loadAd();
    }

    private void loadAd() {
        adWebView = new WebView(this);
        adWebView.setBackgroundColor(android.graphics.Color.TRANSPARENT);

        WebSettings settings = adWebView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowContentAccess(true);
        settings.setAllowFileAccess(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);

        // منع فتح الروابط الإعلانية في متصفح خارجي
        adWebView.setWebViewClient(new android.webkit.WebViewClient());
        adWebView.setWebChromeClient(new WebChromeClient());

        // تحميل HTML الإعلان
        adWebView.loadDataWithBaseURL(
                "https://bauval.org/",
                AD_HTML,
                "text/html",
                "UTF-8",
                null
        );

        // إضافة WebView إلى الـ container
        bannerContainer.removeAllViews();
        bannerContainer.addView(adWebView);
        bannerContainer.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshStreak();
        refreshProgress();
        refreshSoundStatus();
        if (adWebView != null) adWebView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (adWebView != null) adWebView.onPause();
    }

    private void refreshSoundStatus() {
        if (SoundPlayer.isPlaying()) {
            String cur = SoundPlayer.getCurrentSound();
            String name;
            switch (cur) {
                case "rain": name = "🌧 المطر"; break;
                case "forest": name = "🌲 الغابة"; break;
                case "ocean": name = "🌊 البحر"; break;
                case "cafe": name = "☕ المقهى"; break;
                default: name = ""; break;
            }
            tvSoundStatus.setText("يعمل الآن: " + name);
        } else {
            tvSoundStatus.setText("اضغط لاختيار صوتك المفضل");
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        prefs.unregisterOnSharedPreferenceChangeListener(prefListener);
        if (adWebView != null) {
            adWebView.stopLoading();
            adWebView.destroy();
            adWebView = null;
        }
    }

    private int[] taskCounts() {
        int total = 0, done = 0;
        try {
            JSONArray arr = new JSONArray(prefs.getString("tasks", "[]"));
            total = arr.length();
            for (int i = 0; i < total; i++) {
                if (arr.getJSONObject(i).getBoolean("d")) done++;
            }
        } catch (Exception ignored) {
        }
        return new int[]{done, total};
    }

    private void refreshProgress() {
        int[] t = taskCounts();
        ringView.setProgress(t[1] == 0 ? 0 : t[0] * 100 / t[1]);
    }

    private void refreshStreak() {
        int streak = Stats.getStreak(this);
        int today = Stats.getTodaySessions(this);
        tvStreak.setText(streak + " يوم");
        if (streak == 0) {
            tvStreakMsg.setText("أكمل جلسة تركيز لتبدأ سلسلتك");
        } else if (today > 0) {
            tvStreakMsg.setText("أنت على الطريق الصحيح\nاستمر في التقدم");
        } else {
            tvStreakMsg.setText("أكمل جلسة اليوم\nلتحافظ على سلسلتك");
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

        style(btnTabTimer, tag.equals(TAG_TIMER));
        style(btnTabTasks, tag.equals(TAG_TASKS));
        style(btnTabNotes, tag.equals(TAG_NOTES));
    }

    private Fragment createFragment(String tag) {
        switch (tag) {
            case TAG_TASKS: return new TasksFragment();
            case TAG_NOTES: return new NotesFragment();
            default: return new TimerFragment();
        }
    }

    private void style(Button b, boolean on) {
        b.setBackgroundResource(on ? R.drawable.bg_button : android.R.color.transparent);
        b.setTextColor(on ? 0xFFFFFFFF : 0xFF94A3B8);
    }
}
