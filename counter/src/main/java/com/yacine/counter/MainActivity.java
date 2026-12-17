package com.yacine.counter;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(0xFF121212);
        getWindow().setNavigationBarColor(0xFF121212);
        final SharedPreferences prefs = getSharedPreferences("counter", 0);
        WebView w = new WebView(this);
        w.setBackgroundColor(Color.parseColor("#121212"));
        WebSettings s = w.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);          // keeps the count saved
        s.setSupportZoom(true);                // pinch zoom
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);       // no +/- buttons on screen
        float saved = prefs.getFloat("scale", 0f);
        if (saved > 0f) w.setInitialScale(Math.round(saved * 100)); // reopen at last zoom
        w.setWebViewClient(new WebViewClient() {
            @Override public void onScaleChanged(WebView v, float oldScale, float newScale) {
                prefs.edit().putFloat("scale", newScale).apply();
            }
        });
        w.loadUrl("file:///android_asset/index.html");
        setContentView(w);
    }
}
