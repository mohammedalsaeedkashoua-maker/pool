package com.pool.assist;

import java.io.File;

public class Stealth {
    public static boolean isRooted() {
        String[] paths = {
            "/system/app/Superuser.apk", "/sbin/su", "/system/bin/su",
            "/system/xbin/su", "/data/local/xbin/su", "/data/local/bin/su",
            "/system/sd/xbin/su", "/system/bin/failsafe/su", "/data/local/su"
        };
        for (String p : paths) if (new File(p).exists()) return true;
        return false;
    }

    public static boolean isFridaDetected() {
        try {
            java.io.BufferedReader br = new java.io.BufferedReader(
                new java.io.FileReader("/proc/self/maps"));
            String line;
            while ((line = br.readLine()) != null) {
                if (line.contains("frida") || line.contains("gum-js-loop")) {
                    br.close(); return true;
                }
            }
            br.close();
        } catch (Exception e) {}
        return false;
    }
}