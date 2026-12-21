package com.yacine.study;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

public class MainActivity extends Activity {
    WebView w;
    FrameLayout root;
    View fullView;
    WebChromeClient.CustomViewCallback fullCallback;
    static final String HOME = "file:///android_asset/index.html";
    static final String HOME_BTN = "(function(){if(document.getElementById('__home'))return;"
        + "var b=document.createElement('a');b.id='__home';b.href='" + HOME + "';b.textContent='⌂';"
        + "b.style.cssText='position:fixed;bottom:18px;left:18px;width:52px;height:52px;border-radius:50%;"
        + "background:#5146b8;color:#fff;font-size:28px;line-height:52px;text-align:center;text-decoration:none;"
        + "box-shadow:0 4px 14px #0004;z-index:99999;font-family:sans-serif';document.body.appendChild(b);})();";

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(0xFF40358F);
        root = new FrameLayout(this);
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
        // Lets videos go full screen inside the app
        w.setWebChromeClient(new WebChromeClient() {
            @Override public void onShowCustomView(View view, CustomViewCallback cb) {
                if (fullView != null) { cb.onCustomViewHidden(); return; }
                fullView = view; fullCallback = cb;
                view.setBackgroundColor(0xFF000000);
                root.addView(view, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                w.setVisibility(View.GONE);
                getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
            }
            @Override public void onHideCustomView() { exitFull(); }
        });
        root.addView(w, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        if (b != null) w.restoreState(b); else w.loadUrl(HOME);
        setContentView(root);
    }

    void exitFull() {
        if (fullView == null) return;
        root.removeView(fullView); fullView = null;
        w.setVisibility(View.VISIBLE);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);
        if (fullCallback != null) { fullCallback.onCustomViewHidden(); fullCallback = null; }
    }

    @Override protected void onPause() { super.onPause(); w.evaluateJavascript("document.querySelectorAll('video').forEach(function(v){v.pause()})", null); }

    @Override protected void onSaveInstanceState(Bundle o) { super.onSaveInstanceState(o); w.saveState(o); }

    @Override public void onBackPressed() {
        if (fullView != null) exitFull();
        else if (w.canGoBack()) w.goBack();
        else super.onBackPressed();
    }
}
