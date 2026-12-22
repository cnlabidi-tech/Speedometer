package com.yacine.security;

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
    int savedX, savedY;
    static final String HOME = "file:///android_asset/index.html";
    static final String HOME_BTN = "(function(){if(document.getElementById('__home'))return;"
        + "var b=document.createElement('a');b.id='__home';b.href='" + HOME + "';b.textContent='⌂';"
        + "b.style.cssText='position:fixed;bottom:18px;left:18px;width:52px;height:52px;border-radius:50%;"
        + "background:#0f7c74;color:#fff;font-size:28px;line-height:52px;text-align:center;text-decoration:none;"
        + "box-shadow:0 4px 14px #0004;z-index:99999;font-family:sans-serif';document.body.appendChild(b);})();";

    // Remembers the reading position of each lesson page and returns to it next time
    static final String KEEP_POS = "(function(){if(window.__kp)return;window.__kp=1;"
        + "var k='pos:'+location.pathname,t=0;"
        + "function save(){try{localStorage.setItem(k,String(window.scrollY))}catch(e){}}"
        + "var y=0;try{y=parseInt(localStorage.getItem(k))||0}catch(e){}"
        + "if(y>0){var n=0,go=function(){window.scrollTo(0,y);if(++n<6)setTimeout(go,150)};go();}"
        + "window.addEventListener('scroll',function(){clearTimeout(t);t=setTimeout(save,300)},{passive:true});"
        + "window.addEventListener('pagehide',save);"
        + "document.addEventListener('visibilitychange',function(){if(document.hidden)save()});})();";

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(0xFF0B4F4A);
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
                if (!url.endsWith("index.html")) {
                    v.evaluateJavascript(HOME_BTN, null);
                    v.evaluateJavascript(KEEP_POS, null);
                }
            }
        });
        // Lets videos go full screen inside the app
        w.setWebChromeClient(new WebChromeClient() {
            @Override public void onShowCustomView(View view, CustomViewCallback cb) {
                if (fullView != null) { cb.onCustomViewHidden(); return; }
                fullView = view; fullCallback = cb;
                savedX = w.getScrollX(); savedY = w.getScrollY(); // remember where the page was
                view.setBackgroundColor(0xFF000000);
                root.addView(view, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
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
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);
        if (fullCallback != null) { fullCallback.onCustomViewHidden(); fullCallback = null; }
        final int x = savedX, y = savedY;
        // return to the same place on the page
        w.post(new Runnable() { public void run() { w.scrollTo(x, y); } });
        w.postDelayed(new Runnable() { public void run() { w.scrollTo(x, y); } }, 250);
        w.postDelayed(new Runnable() { public void run() { w.scrollTo(x, y); } }, 600);
    }

    @Override protected void onPause() {
        super.onPause();
        w.evaluateJavascript("document.querySelectorAll('video').forEach(function(v){v.pause()});"
            + "try{if(location.pathname.indexOf('index.html')<0)localStorage.setItem('pos:'+location.pathname,String(window.scrollY))}catch(e){}", null);
    }

    @Override protected void onSaveInstanceState(Bundle o) { super.onSaveInstanceState(o); w.saveState(o); }

    @Override public void onBackPressed() {
        if (fullView != null) exitFull();
        else if (w.canGoBack()) w.goBack();
        else super.onBackPressed();
    }
}
