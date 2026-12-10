package com.yacine.speedo;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity implements LocationListener {
    static final int BG = 0xFF0B0F14, CARD = 0xFF151B23, WHITE = 0xFFFFFFFF,
            GREEN = 0xFF2EE59D, RED = 0xFFFF4D5E, GREY = 0xFF8A96A3, ORANGE = 0xFFFFB020;
    static final float MAX_ACCURACY_M = 20f;   // ignore weak GPS fixes
    static final float MAX_SANE_KMH = 300f;    // ignore GPS spikes

    LocationManager lm;
    SharedPreferences prefs;
    TextView tvSpeed, tvMax, tvAvg, tvDist, tvTime, tvGps, tvAllTime;
    Button btnTrip;

    boolean tripOn = false;
    float tripMax = 0f, distM = 0f;
    long tripStart = 0, movingMs = 0, lastFixTime = 0;
    Location last;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(128); // FLAG_KEEP_SCREEN_ON
        prefs = getSharedPreferences("speedo", 0);
        lm = (LocationManager) getSystemService("location");
        buildUi();
        refreshAllTime();
        if (checkSelfPermission("android.permission.ACCESS_FINE_LOCATION") != 0)
            requestPermissions(new String[]{"android.permission.ACCESS_FINE_LOCATION",
                    "android.permission.ACCESS_COARSE_LOCATION"}, 1);
        else startGps();
    }

    @Override public void onRequestPermissionsResult(int c, String[] p, int[] r) {
        if (r.length > 0 && r[0] == 0) startGps();
        else tvGps.setText("لازم تسمح بالموقع (GPS) لكي يعمل العداد");
    }

    void startGps() {
        try {
            if (!lm.isProviderEnabled("gps")) tvGps.setText("شغّل الـ GPS من إعدادات الهاتف");
            else tvGps.setText("يبحث عن إشارة GPS... (اخرج لمكان مكشوف)");
            lm.requestLocationUpdates("gps", 500, 0f, this, Looper.getMainLooper());
        } catch (Exception e) { tvGps.setText("خطأ GPS: " + e.getMessage()); }
    }

    @Override public void onLocationChanged(Location loc) {
        float acc = loc.hasAccuracy() ? loc.getAccuracy() : 999f;
        float kmh = loc.hasSpeed() ? loc.getSpeed() * 3.6f : 0f;
        boolean good = acc <= MAX_ACCURACY_M && kmh < MAX_SANE_KMH;
        if (kmh < 2f) kmh = 0f; // standing still jitter
        tvSpeed.setText(String.valueOf(Math.round(kmh)));
        tvGps.setText(good ? "GPS جيد  (دقة " + Math.round(acc) + " م)" : "GPS ضعيف  (دقة " + Math.round(acc) + " م)");
        tvGps.setTextColor(good ? GREEN : ORANGE);

        if (tripOn && good) {
            if (kmh > tripMax) { tripMax = kmh; saveRecord(kmh); }
            if (last != null) {
                float d = last.distanceTo(loc);
                long dt = loc.getTime() - last.getTime();
                if (kmh > 3f && d < 200f) { distM += d; if (dt > 0 && dt < 10000) movingMs += dt; }
            }
            last = loc;
        }
        updateTripViews();
    }

    void saveRecord(float kmh) {
        prefs.edit().putFloat("lastTripMax", tripMax).apply();
        if (kmh > prefs.getFloat("allTimeMax", 0f)) prefs.edit().putFloat("allTimeMax", kmh).apply();
        refreshAllTime();
    }

    void refreshAllTime() {
        tvAllTime.setText("أقصى سرعة على الإطلاق: " + Math.round(prefs.getFloat("allTimeMax", 0f))
                + " كم/س     آخر رحلة: " + Math.round(prefs.getFloat("lastTripMax", 0f)) + " كم/س");
    }

    void updateTripViews() {
        tvMax.setText(String.valueOf(Math.round(tripMax)));
        tvDist.setText(String.format(java.util.Locale.US, "%.2f", distM / 1000f));
        long sec = tripOn ? (SystemClock.elapsedRealtime() - tripStart) / 1000 : 0;
        tvTime.setText(String.format(java.util.Locale.US, "%d:%02d", sec / 60, sec % 60));
        float avg = movingMs > 0 ? (distM / 1000f) / (movingMs / 3600000f) : 0f;
        tvAvg.setText(String.valueOf(Math.round(avg)));
    }

    void toggleTrip() {
        if (!tripOn) {
            tripOn = true; tripMax = 0; distM = 0; movingMs = 0; last = null;
            tripStart = SystemClock.elapsedRealtime();
            btnTrip.setText("إنهاء الرحلة"); btnTrip.setBackgroundColor(RED);
        } else {
            tripOn = false;
            btnTrip.setText("ابدأ رحلة"); btnTrip.setBackgroundColor(GREEN);
            Toast.makeText(this, "أقصى سرعة في الرحلة: " + Math.round(tripMax) + " كم/س", 1).show();
        }
        updateTripViews();
    }

    // Required on Android < 11 (abstract there)
    @Override public void onProviderEnabled(String p) { tvGps.setText("GPS يعمل، يبحث عن إشارة..."); }
    @Override public void onProviderDisabled(String p) { tvGps.setText("الـ GPS مطفأ! شغّله من الإعدادات"); tvGps.setTextColor(RED); }
    @Override public void onStatusChanged(String p, int s, Bundle b) {}

    @Override protected void onDestroy() { try { lm.removeUpdates(this); } catch (Exception e) {} super.onDestroy(); }

    // ---------- UI ----------
    int dp(int v) { return (int) (v * 3); }

    TextView label(String s, float size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color); t.setGravity(17);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    TextView[] stat(LinearLayout row, String title, String unit, int color) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(1); box.setGravity(17); box.setBackgroundColor(CARD);
        box.setPadding(dp(4), dp(10), dp(4), dp(10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
        lp.setMargins(dp(4), dp(4), dp(4), dp(4));
        TextView v = label("0", 34, color, true);
        box.addView(label(title, 13, GREY, false));
        box.addView(v);
        box.addView(label(unit, 12, GREY, false));
        row.addView(box, lp);
        return new TextView[]{v};
    }

    void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(1); root.setGravity(1); root.setBackgroundColor(BG);
        root.setPadding(dp(8), dp(16), dp(8), dp(8));

        tvGps = label("...", 14, ORANGE, false);
        root.addView(tvGps);

        tvSpeed = label("0", 130, WHITE, true);
        root.addView(tvSpeed);
        root.addView(label("كم/س", 20, GREY, false));

        LinearLayout r1 = new LinearLayout(this); r1.setOrientation(0);
        tvMax = stat(r1, "أقصى سرعة", "كم/س", RED)[0];
        tvAvg = stat(r1, "المتوسط", "كم/س", GREEN)[0];
        root.addView(r1, new LinearLayout.LayoutParams(-1, -2, 0f));

        LinearLayout r2 = new LinearLayout(this); r2.setOrientation(0);
        tvDist = stat(r2, "المسافة", "كم", WHITE)[0];
        tvTime = stat(r2, "مدة الرحلة", "دقيقة:ثانية", WHITE)[0];
        root.addView(r2, new LinearLayout.LayoutParams(-1, -2, 0f));

        btnTrip = new Button(this);
        btnTrip.setText("ابدأ رحلة"); btnTrip.setTextSize(22); btnTrip.setTextColor(BG);
        btnTrip.setBackgroundColor(GREEN);
        btnTrip.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { toggleTrip(); } });
        LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(-1, dp(60), 0f);
        bl.setMargins(dp(4), dp(14), dp(4), dp(8));
        root.addView(btnTrip, bl);

        tvAllTime = label("", 13, GREY, false);
        root.addView(tvAllTime);

        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(BG);
        sv.addView(root);
        setContentView(sv);
        updateTripViews();
    }
}
