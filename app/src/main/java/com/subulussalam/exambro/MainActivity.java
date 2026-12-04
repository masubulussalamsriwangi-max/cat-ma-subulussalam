package com.subulussalam.exambro;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.WindowManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private static final String URL_UJIAN = "https://sas.masbl.my.id";
    private static final String KUNCI_RAHASIA = "ExambroMASubulussalam2026_AntiCurang";
    private static final String PIN_KELUAR = "1234";

    private WebView webView;
    private boolean isDialogShowing = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        LinearLayout rootLayout = new LinearLayout(this);
        rootLayout.setOrientation(LinearLayout.VERTICAL);
        rootLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT));

        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setBackgroundColor(Color.parseColor("#0F5132"));
        topBar.setPadding(24, 16, 24, 16);
        topBar.setGravity(Gravity.CENTER_VERTICAL);

        TextView titleView = new TextView(this);
        titleView.setText("Exambro MA Subulussalam (Mode Terkunci)");
        titleView.setTextColor(Color.WHITE);
        titleView.setTextSize(14);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
        titleView.setLayoutParams(titleParams);

        Button exitBtn = new Button(this);
        exitBtn.setText("Keluar");
        exitBtn.setTextSize(12);
        exitBtn.setTextColor(Color.WHITE);
        exitBtn.setBackgroundColor(Color.parseColor("#DC3545"));
        exitBtn.setPadding(20, 8, 20, 8);
        exitBtn.setOnClickListener(v -> showExitDialog());

        topBar.addView(titleView);
        topBar.addView(exitBtn);

        webView = new WebView(this);
        LinearLayout.LayoutParams webParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1.0f);
        webView.setLayoutParams(webParams);

        rootLayout.addView(topBar);
        rootLayout.addView(webView);
        setContentView(rootLayout);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setSupportZoom(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);

        String defaultUA = settings.getUserAgentString();
        settings.setUserAgentString(defaultUA + " " + KUNCI_RAHASIA);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                view.loadUrl(request.getUrl().toString());
                return true;
            }
        });
        webView.setWebChromeClient(new WebChromeClient());
        webView.loadUrl(URL_UJIAN);

        try {
            startLockTask();
        } catch (Exception ignored) {
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (!hasFocus && !isDialogShowing) {
            try {
                ToneGenerator toneGen = new ToneGenerator(AudioManager.STREAM_ALARM, 100);
                toneGen.startTone(ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK, 1500);
            } catch (Exception ignored) {
            }
            Toast.makeText(this, "PERINGATAN! Dilarang membuka Floating Window atau aplikasi lain!", Toast.LENGTH_LONG).show();
            webView.loadUrl(URL_UJIAN);
        }
    }

    @Override
    public void onBackPressed() {
        Toast.makeText(this, "Tombol kembali dinonaktifkan selama ujian berlangsung.", Toast.LENGTH_SHORT).show();
    }

    private void showExitDialog() {
        isDialogShowing = true;
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Keluar Ujian");
        builder.setMessage("Masukkan PIN Pengawas untuk menutup aplikasi:");

        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        input.setHint("Masukkan PIN");
        builder.setView(input);

        builder.setPositiveButton("Keluar", (dialog, which) -> {
            isDialogShowing = false;
            String pin = input.getText().toString().trim();
            if (pin.equals(PIN_KELUAR)) {
                try {
                    stopLockTask();
                } catch (Exception ignored) {
                }
                finishAndRemoveTask();
            } else {
                Toast.makeText(MainActivity.this, "PIN Salah!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Batal", (dialog, which) -> {
            isDialogShowing = false;
            dialog.cancel();
        });

        builder.setOnDismissListener(dialog -> isDialogShowing = false);
        builder.show();
    }
}
