package com.pool.assist;

import android.app.Activity;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;

public class MainActivity extends Activity {
    private static final int REQ_OVERLAY = 100;
    private static final int REQ_PROJECTION = 101;
    private MediaProjectionManager mpm;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        mpm = (MediaProjectionManager) getSystemService(MEDIA_PROJECTION_SERVICE);
        
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(48, 96, 48, 48);
        root.setBackgroundColor(Color.parseColor("#0c1018"));
        
        TextView tv = new TextView(this);
        tv.setText("Pool Assist\n\n1. امنح إذن الـ Overlay\n2. امنح إذن قراءة الشاشة\n3. شغّل الخدمة\n4. افتح 8 Ball Pool");
        tv.setTextColor(Color.parseColor("#cfe8ff"));
        tv.setTextSize(16);
        tv.setPadding(0, 0, 0, 50);
        root.addView(tv);

        Button btnOverlay = new Button(this);
        btnOverlay.setText("1. إذن الـ Overlay");
        btnOverlay.setOnClickListener(v -> startActivityForResult(
            new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName())), REQ_OVERLAY));
        root.addView(btnOverlay);

        Button btnProj = new Button(this);
        btnProj.setText("2. إذن قراءة الشاشة");
        btnProj.setOnClickListener(v -> startActivityForResult(mpm.createScreenCaptureIntent(), REQ_PROJECTION));
        root.addView(btnProj);

        Button btnStart = new Button(this);
        btnStart.setText("3. تشغيل الخدمة");
        btnStart.setOnClickListener(v -> {
            Intent i = new Intent(this, OverlayService.class);
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(i); else startService(i);
        });
        root.addView(btnStart);

        setContentView(root);
    }

    @Override protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == REQ_PROJECTION && res == RESULT_OK && data != null) {
            OverlayService.projectionData = data;
            OverlayService.projectionResult = res;
        }
    }
}