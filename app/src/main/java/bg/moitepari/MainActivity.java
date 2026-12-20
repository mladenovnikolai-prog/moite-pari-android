package bg.moitepari;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.JsResult;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
    static final String BASE = "https://mladenovnikolai-prog.github.io/moite-pari/index.html";
    private WebView web;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        web = new WebView(this);
        setContentView(web);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);

        web.addJavascriptInterface(new Bridge(this), "AndroidBridge");
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, android.webkit.WebResourceRequest request) {
                Uri u = request.getUrl();
                if ("mladenovnikolai-prog.github.io".equals(u.getHost())) return false;
                if (u.getHost() != null && (u.getHost().endsWith("firebaseapp.com") || u.getHost().endsWith("gstatic.com"))) return false;
                startActivity(new Intent(Intent.ACTION_VIEW, u));
                return true;
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onJsAlert(WebView view, String url, String message, final JsResult result) {
                new AlertDialog.Builder(MainActivity.this).setMessage(message)
                        .setPositiveButton("OK", (d, w) -> result.confirm())
                        .setOnCancelListener(d -> result.confirm()).show();
                return true;
            }

            @Override
            public boolean onJsConfirm(WebView view, String url, String message, final JsResult result) {
                new AlertDialog.Builder(MainActivity.this).setMessage(message)
                        .setPositiveButton("OK", (d, w) -> result.confirm())
                        .setNegativeButton("Cancel", (d, w) -> result.cancel())
                        .setOnCancelListener(d -> result.cancel()).show();
                return true;
            }
        });
        load(getIntent());
    }

    private void load(Intent i) {
        String add = i == null ? null : i.getStringExtra("add");
        web.loadUrl(add != null ? BASE + "?add=" + add : BASE);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        load(intent);
    }

    @Override
    public void onBackPressed() {
        finish();
    }

    /** Мост към страницата: приложението подава общата наличност за уиджета. */
    public static class Bridge {
        private final Context ctx;

        Bridge(Context c) {
            ctx = c.getApplicationContext();
        }

        @JavascriptInterface
        public void setTotal(String total) {
            SharedPreferences p = ctx.getSharedPreferences("mm", Context.MODE_PRIVATE);
            if (!total.equals(p.getString("total", ""))) {
                p.edit().putString("total", total).apply();
                WidgetProvider.refresh(ctx);
            }
        }
    }
}
