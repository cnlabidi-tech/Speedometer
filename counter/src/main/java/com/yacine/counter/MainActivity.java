package com.yacine.counter;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;

public class MainActivity extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(0xFF121212);
        getWindow().setNavigationBarColor(0xFF121212);
        WebView w = new WebView(this);
        w.setBackgroundColor(Color.parseColor("#121212"));
        WebSettings s = w.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true); // keeps the count saved (localStorage)
        w.loadUrl("file:///android_asset/index.html");
        setContentView(w);
    }
}
