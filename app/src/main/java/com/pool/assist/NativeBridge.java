package com.pool.assist;

import android.webkit.JavascriptInterface;

public class NativeBridge {
    private final ScreenReader screen;

    public NativeBridge(ScreenReader s) {
        this.screen = s;
    }

    @JavascriptInterface public void setAim(double angle) {
        screen.setAimAngle((float) angle);
    }
    
    @JavascriptInterface public void setPower(double power) {
        screen.setPower((float) power);
    }
    
    @JavascriptInterface public void calibrate(int x1, int y1, int x2, int y2) {
        screen.calibrate(x1, y1, x2, y2);
    }
    
    @JavascriptInterface public boolean isRooted() {
        return Stealth.isRooted();
    }
    
    @JavascriptInterface public boolean isFridaDetected() {
        return Stealth.isFridaDetected();
    }
}