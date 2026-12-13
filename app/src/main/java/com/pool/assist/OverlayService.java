package com.pool.assist;

import android.app.*;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.*;
import android.view.*;
import android.webkit.*;
import org.json.JSONObject;

public class OverlayService extends Service {
    public static Intent projectionData = null;
    public static int projectionResult = 0;
    private WebView webView;
    private Handler handler = new Handler(Looper.getMainLooper());
    private ScreenReader screen;

    @Override public void onCreate() {
        super.onCreate();
        screen = new ScreenReader(this);
        if (projectionData != null) screen.start(projectionResult, projectionData);
        
        String CH = "pool_ch";
        NotificationManager nm = getSystemService(NotificationManager.class);
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(new NotificationChannel(CH, "Pool Service", NotificationManager.IMPORTANCE_LOW));
        }
        startForeground(1, new Notification.Builder(this, CH)
            .setContentTitle("Pool Assist شغال")
            .setSmallIcon(android.R.drawable.ic_menu_view).build());

        webView = new WebView(this);
        webView.setBackgroundColor(0x00000000);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.addJavascriptInterface(new NativeBridge(screen), "NativeBridge");
        webView.loadUrl("file:///android_asset/index.html");

        WindowManager wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.START;
        wm.addView(webView, params);
        
        handler.post(hookLoop);
    }

    private final Runnable hookLoop = new Runnable() {
        @Override public void run() {
            try {
                JSONObject state = screen.readState();
                if (state != null && webView != null) {
                    webView.post(() -> webView.evaluateJavascript("window.onGameState(" + JSONObject.quote(state.toString()) + ");", null));
                }
            } catch (Exception e) {}
            handler.postDelayed(this, 33);
        }
    };
    
    @Override public IBinder onBind(Intent i) { return null; }
}