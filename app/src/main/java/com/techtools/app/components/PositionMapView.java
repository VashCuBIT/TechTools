package com.techtools.app.components;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.net.http.HttpResponseCache;
import android.util.AttributeSet;
import android.util.LruCache;
import android.view.View;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** A GPS-centered raster map. Fetches only tiles intersecting the visible viewport. */
public final class PositionMapView extends View {
    public interface Listener { void state(boolean loading, boolean incomplete); }
    private static final double MAX_LAT = 85.05112878;
    private static final int MIN_ZOOM = 2, MAX_ZOOM = 18;
    private final float tileSize = 256 * getResources().getDisplayMetrics().density;
    private final Paint brush = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final LruCache<String, Bitmap> cache = new LruCache<>(32);
    private final Map<String, RectF> visible = new LinkedHashMap<>();
    private final Set<String> pending = new HashSet<>(), failed = new HashSet<>();
    private ExecutorService worker;
    private Listener listener;
    private int zoom = 15;
    private double lat, lon;
    private boolean hasFix;

    public PositionMapView(Context context, AttributeSet attrs) { super(context, attrs); }
    public void setListener(Listener listener) { this.listener = listener; }

    public void position(double latitude, double longitude) {
        hasFix = true;
        lat = latitude;
        lon = longitude;
        update();
    }

    public void clearPosition() {
        hasFix = false;
        visible.clear();
        failed.clear();
        invalidate();
    }

    public void zoomBy(int step) {
        zoom = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, zoom + step));
        update();
    }

    public boolean canZoom(int step) { return zoom + step >= MIN_ZOOM && zoom + step <= MAX_ZOOM; }
    public void retry() { failed.clear(); update(); }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        worker = Executors.newFixedThreadPool(2);
        update();
    }

    @Override protected void onDetachedFromWindow() {
        worker.shutdownNow();
        worker = null;
        pending.clear();
        super.onDetachedFromWindow();
    }

    @Override protected void onSizeChanged(int w, int h, int oldW, int oldH) { update(); }

    private void update() {
        if (!hasFix || worker == null || getWidth() == 0 || getHeight() == 0) return;
        int side = 1 << zoom;
        double x = (lon + 180) / 360 * side;
        double radians = Math.toRadians(Math.max(-MAX_LAT, Math.min(MAX_LAT, lat)));
        double y = (1 - Math.log(Math.tan(radians) + 1 / Math.cos(radians)) / Math.PI) * side / 2;
        double left = x - getWidth() / (2.0 * tileSize), top = y - getHeight() / (2.0 * tileSize);
        int right = (int) Math.ceil(left + getWidth() / tileSize);
        int bottom = Math.min(side, (int) Math.ceil(top + getHeight() / tileSize));
        visible.clear();
        for (int row = Math.max(0, (int) Math.floor(top)); row < bottom; row++) {
            for (int col = (int) Math.floor(left); col < right; col++) {
                String key = zoom + "/" + Math.floorMod(col, side) + "/" + row;
                float px = (float)((col-left)*tileSize), py = (float)((row-top)*tileSize);
                visible.put(key, new RectF(px, py, px + tileSize, py + tileSize));
                if (cache.get(key) == null && !failed.contains(key) && pending.add(key)) fetch(key);
            }
        }
        failed.retainAll(visible.keySet());
        notifyState();
        invalidate();
    }

    private void fetch(String key) {
        ExecutorService owner = worker;
        owner.execute(() -> {
            Bitmap bitmap = loadTile(key);
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                if (owner != worker) return;
                pending.remove(key);
                if (bitmap != null) cache.put(key, bitmap);
                else if (visible.containsKey(key)) failed.add(key);
                notifyState();
                invalidate();
            });
        });
    }

    private Bitmap loadTile(String key) {
        HttpURLConnection connection = null;
        try {
            if (HttpResponseCache.getInstalled() == null) {
                HttpResponseCache.install(new File(getContext().getCacheDir(), "map-http"), 16L * 1024 * 1024);
            }
            connection = (HttpURLConnection) new URL("https://tile.openstreetmap.org/" + key + ".png").openConnection();
            connection.setRequestProperty("User-Agent", "TechTools-Android/1.0 (+https://github.com/VashCuBIT/TechTools)");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(7000);
            if (connection.getResponseCode() != 200) return null;
            try (InputStream in = connection.getInputStream()) { return BitmapFactory.decodeStream(in); }
        } catch (IOException e) { return null; }
        finally { if (connection != null) connection.disconnect(); }
    }

    private void notifyState() {
        if (listener == null || !hasFix) return;
        boolean loading = false, missing = false;
        for (String key : visible.keySet()) {
            loading |= pending.contains(key);
            missing |= failed.contains(key);
        }
        listener.state(loading, missing);
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(0xff384c59);
        brush.setColor(Color.WHITE);
        boolean hasTiles = false;
        for (Map.Entry<String,RectF> tile : visible.entrySet()) {
            Bitmap image = cache.get(tile.getKey());
            if (image != null) {
                canvas.drawBitmap(image, null, tile.getValue(), brush);
                hasTiles = true;
            }
        }
        if (!hasFix || !hasTiles) return;
        float x=getWidth()/2f, y=getHeight()/2f, density=getResources().getDisplayMetrics().density;
        brush.setColor(0x662d81ed);
        canvas.drawCircle(x, y, 15*density, brush);
        brush.setColor(Color.WHITE);
        canvas.drawCircle(x, y, 8*density, brush);
        brush.setColor(0xff146bce);
        canvas.drawCircle(x, y, 5*density, brush);
    }
}
