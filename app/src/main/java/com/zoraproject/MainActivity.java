package com.zoraproject;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private EditText phoneInput;
    private EditText delayInput;
    private TextView logView;
    private Button delayButton;
    private boolean delayRunning = false;
    private final Runnable delayTask = new Runnable() {
        @Override public void run() {
            delayRunning = false;
            delayButton.setEnabled(true);
            appendLog("Delay selesai.");
        }
    };

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);

        phoneInput = findViewById(R.id.phoneInput);
        delayInput = findViewById(R.id.delayInput);
        logView = findViewById(R.id.logView);
        delayButton = findViewById(R.id.delayButton);

        String savedLabel = getPreferences(MODE_PRIVATE)
                .getString("reference_label", "");
        phoneInput.setText(savedLabel);

        findViewById(R.id.crashButton).setOnClickListener(v -> runCrashHandlingTest());
        findViewById(R.id.recoveryButton).setOnClickListener(v -> runRecoveryTest());
        findViewById(R.id.jsButton).setOnClickListener(v -> openLocalChatLockDemo());
        delayButton.setOnClickListener(v -> runDelayTest());
        findViewById(R.id.clearButton).setOnClickListener(v -> logView.setText("Log dibersihkan.\n"));

        phoneInput.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) saveReferenceLabel();
        });

        appendLog("Aplikasi aktif. Semua modul berjalan lokal.");
    }

    private void saveReferenceLabel() {
        String value = phoneInput.getText().toString().trim();
        getPreferences(MODE_PRIVATE).edit()
                .putString("reference_label", value).apply();
    }

    private void appendLog(String message) {
        String time = new SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                .format(new Date());
        logView.append("[" + time + "] " + message + "\n");
    }

    private void runCrashHandlingTest() {
        appendLog("Memulai uji penanganan exception lokal.");
        try {
            throw new IllegalStateException("ZORA_LOCAL_TEST_EXCEPTION");
        } catch (RuntimeException exception) {
            appendLog("Exception tertangkap: " + exception.getMessage());
            appendLog("Aplikasi tetap berjalan.");
        }
    }

    private void runRecoveryTest() {
        appendLog("Menyimpan state Activity.");
        saveReferenceLabel();
        getPreferences(MODE_PRIVATE).edit()
                .putLong("last_recovery_test", System.currentTimeMillis())
                .apply();
        appendLog("State tersimpan. Menguji pemulihan tampilan.");
        recreate();
    }

    private void openLocalChatLockDemo() {
        WebView webView = new WebView(this);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(false);
        webView.setBackgroundColor(0xFF111018);
        webView.setWebViewClient(new WebViewClient());
        String html = "<!doctype html><html><head><meta name='viewport' content='width=device-width,initial-scale=1'>"
                + "<style>body{background:#111018;color:#fff;font-family:sans-serif;padding:22px}"
                + ".card{background:#201B2A;border-radius:18px;padding:20px}input,button{box-sizing:border-box;width:100%;padding:14px;margin-top:12px;border:0;border-radius:10px}"
                + "button{background:#8150D0;color:white;font-weight:bold}small{color:#BCA6DF}</style></head><body>"
                + "<div class='card'><h2>Chat Lock Demo</h2><small>Ruang chat lokal ZORAPROJECT</small>"
                + "<p id='state'>Status: TERKUNCI</p><input id='pin' type='password' inputmode='numeric' placeholder='Masukkan PIN demo'>"
                + "<button onclick='toggleLock()'>BUKA / KUNCI</button><p id='result'></p></div>"
                + "<script>let locked=true;function toggleLock(){let p=document.getElementById('pin').value;"
                + "if(locked&&p!=='6666'){document.getElementById('result').textContent='PIN demo salah';return;}"
                + "locked=!locked;document.getElementById('state').textContent='Status: '+(locked?'TERKUNCI':'TERBUKA');"
                + "document.getElementById('result').textContent='Status ruang lokal diperbarui';}</script></body></html>";

        new AlertDialog.Builder(this)
                .setTitle("JavaScript Chat Lock")
                .setView(webView)
                .setPositiveButton("TUTUP", (dialog, which) -> webView.destroy())
                .setOnCancelListener(dialog -> webView.destroy())
                .show();
        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null);
        appendLog("Demo kunci chat JavaScript lokal dibuka.");
    }

    private void runDelayTest() {
        if (delayRunning) {
            Toast.makeText(this, "Delay sedang berjalan.", Toast.LENGTH_SHORT).show();
            return;
        }
        String raw = delayInput.getText().toString().trim();
        if (raw.isEmpty()) {
            delayInput.setError("Masukkan durasi milidetik");
            return;
        }
        long delay;
        try {
            delay = Long.parseLong(raw);
        } catch (NumberFormatException e) {
            delayInput.setError("Angka tidak valid");
            return;
        }
        if (delay < 100 || delay > 60000) {
            delayInput.setError("Gunakan 100 sampai 60000 ms");
            return;
        }
        delayRunning = true;
        delayButton.setEnabled(false);
        appendLog("Delay dimulai: " + delay + " ms.");
        handler.postDelayed(delayTask, delay);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(delayTask);
        super.onDestroy();
    }
}
