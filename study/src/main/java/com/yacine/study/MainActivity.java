package com.yacine.study;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
    WebView w;
    static final String HOME = "file:///android_asset/index.html";
    // Small floating "home" button added to every lesson page
    static final String HOME_BTN = "(function(){if(document.getElementById('__home'))return;"
        + "var b=document.createElement('a');b.id='__home';b.href='" + HOME + "';b.textContent='⌂';"
        + "b.style.cssText='position:fixed;bottom:18px;left:18px;width:52px;height:52px;border-radius:50%;"
        + "background:#5146b8;color:#fff;font-size:28px;line-height:52px;text-align:center;text-decoration:none;"
        + "box-shadow:0 4px 14px #0004;z-index:99999;font-family:sans-serif';document.body.appendChild(b);})();";

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(0xFF40358F);
        w = new WebView(this);
        WebSettings s = w.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setSupportZoom(true);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        s.setTextZoom(100);
        w.setWebViewClient(new WebViewClient() {
            @Override public void onPageFinished(WebView v, String url) {
                if (!url.endsWith("index.html")) v.evaluateJavascript(HOME_BTN, null);
            }
        });
        if (b != null) w.restoreState(b); else w.loadUrl(HOME);
        setContentView(w);
    }

    @Override protected void onSaveInstanceState(Bundle o) { super.onSaveInstanceState(o); w.saveState(o); }

    @Override public void onBackPressed() {
        if (w.canGoBack()) w.goBack(); else super.onBackPressed();
    }
}
