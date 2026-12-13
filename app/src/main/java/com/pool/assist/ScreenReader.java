package com.pool.assist;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.PixelFormat;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.Image;
import android.media.ImageReader;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import org.json.JSONArray;
import org.json.JSONObject;

public class ScreenReader {
    private Context ctx;
    private MediaProjection projection;
    private VirtualDisplay display;
    private ImageReader imageReader;
    private int width, height, dpi;
    private float aimAngle = 0f, power = 0.7f;
    private int tableX = 0, tableY = 0, tableW = 0, tableH = 0;
    private volatile JSONObject lastState = null;

    public ScreenReader(Context c) {
        ctx = c;
        DisplayMetrics dm = c.getResources().getDisplayMetrics();
        width = dm.widthPixels; height = dm.heightPixels; dpi = dm.densityDpi;
    }

    public void start(int resultCode, Intent data) {
        MediaProjectionManager mpm = (MediaProjectionManager) ctx.getSystemService(Context.MEDIA_PROJECTION_SERVICE);
        projection = mpm.getMediaProjection(resultCode, data);
        if (projection == null) return;

        imageReader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2);
        display = projection.createVirtualDisplay("pool", width, height, dpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            imageReader.getSurface(), null, null);

        Handler h = new Handler(Looper.getMainLooper());
        imageReader.setOnImageAvailableListener(r -> {
            Image img = null;
            try {
                img = r.acquireLatestImage();
                if (img == null) return;
                Image.Plane p = img.getPlanes()[0];
                java.nio.ByteBuffer buf = p.getBuffer();
                Bitmap bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
                bmp.copyPixelsFromBuffer(buf);
                lastState = analyze(bmp);
                bmp.recycle();
            } catch (Exception e) {
            } finally { if (img != null) img.close(); }
        }, h);
    }

    private JSONObject analyze(Bitmap bmp) {
        if (tableW <= 0) return null;
        
        JSONObject s = new JSONObject();
        try {
            JSONObject cue = null;
            JSONArray balls = new JSONArray();
            
            int step = 8;
            for (int y = tableY; y < tableY + tableH; y += step) {
                for (int x = tableX; x < tableX + tableW; x += step) {
                    int px = bmp.getPixel(x, y);
                    int r = (px >> 16) & 0xFF;
                    int g = (px >> 8) & 0xFF;
                    int b = px & 0xFF;
                    
                    if (r > 220 && g > 220 && b > 220) {
                        if (cue == null) {
                            cue = new JSONObject();
                            cue.put("x", x + step/2);
                            cue.put("y", y + step/2);
                            cue.put("active", true);
                        }
                    }
                    else if ((Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b))) > 80) {
                        JSONObject ball = new JSONObject();
                        ball.put("x", x + step/2);
                        ball.put("y", y + step/2);
                        ball.put("active", true);
                        ball.put("id", balls.length());
                        ball.put("color", String.format("#%02x%02x%02x", r, g, b));
                        balls.put(ball);
                    }
                }
            }

            if (cue == null) {
                cue = new JSONObject();
                cue.put("x", tableX + tableW / 4.0);
                cue.put("y", tableY + tableH / 2.0);
                cue.put("active", true);
            }
            
            s.put("cue", cue);
            s.put("balls", balls);

            JSONArray pockets = new JSONArray();
            int[][] corners = {
                {tableX, tableY}, {tableX + tableW/2, tableY}, {tableX + tableW, tableY},
                {tableX, tableY + tableH}, {tableX + tableW/2, tableY + tableH}, {tableX + tableW, tableY + tableH}
            };
            for (int[] c : corners) {
                JSONObject p = new JSONObject();
                p.put("x", c[0]); p.put("y", c[1]);
                pockets.put(p);
            }
            s.put("pockets", pockets);

            JSONObject t = new JSONObject();
            t.put("x", tableX); t.put("y", tableY); t.put("w", tableW); t.put("h", tableH);
            s.put("table", t);
            s.put("aim", aimAngle);
            s.put("power", power);
            s.put("source", "screen");
        } catch (Exception e) {}
        return s;
    }

    public void calibrate(int x1, int y1, int x2, int y2) {
        tableX = Math.min(x1, x2);
        tableY = Math.min(y1, y2);
        tableW = Math.abs(x2 - x1);
        tableH = Math.abs(y2 - y1);
    }

    public void setAimAngle(float a) { aimAngle = a; }
    public void setPower(float p) { power = p; }
    public JSONObject readState() { return lastState; }
}