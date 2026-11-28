package com.techtools.app.ui.tools;

import com.techtools.app.R;

import android.Manifest;
import android.view.View;
import android.content.Intent;
import android.net.Uri;
import com.techtools.app.databinding.GpsMapBinding;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Looper;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import java.util.Locale;

public final class GpsFragment extends InstrumentFragment implements LocationListener {
    private LocationManager manager;
    private GpsMapBinding map;
    private boolean listening;
    private final android.os.Handler handler = new android.os.Handler(Looper.getMainLooper());
    private final Runnable timeout = () -> {
        stopListening();
        ui.reading.setText(R.string.gps_timeout);
    };
    private static final String FINE = Manifest.permission.ACCESS_FINE_LOCATION;
    private static final String COARSE = Manifest.permission.ACCESS_COARSE_LOCATION;
    private final ActivityResultLauncher<String[]> permission = registerForActivityResult(
            new ActivityResultContracts.RequestMultiplePermissions(), ignored -> {
                if (isResumed()) refresh();
            });

    @Override protected void configure() {
        map = GpsMapBinding.inflate(getLayoutInflater(), ui.visualization, true);
        ui.visualization.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
        map.credits.setOnClickListener(v -> {
            Intent license = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.openstreetmap.org/copyright"));
            try { startActivity(license); } catch (android.content.ActivityNotFoundException ignored) { }
        });
        map.map.setListener((loading, incomplete) -> {
            map.tilesLoading.setVisibility(loading ? View.VISIBLE : View.GONE);
            map.retry.setVisibility(incomplete && !loading ? View.VISIBLE : View.GONE);
        });
        map.retry.setOnClickListener(v -> map.map.retry());
        map.zoomIn.setOnClickListener(v -> zoom(1));
        map.zoomOut.setOnClickListener(v -> zoom(-1));
        manager = requireContext().getSystemService(LocationManager.class);
    }

    private void zoom(int step) {
        map.map.zoomBy(step);
        map.zoomIn.setEnabled(map.map.canZoom(1));
        map.zoomOut.setEnabled(map.map.canZoom(-1));
    }

    @Override public void onDestroyView() {
        map.map.setListener(null);
        map = null;
        super.onDestroyView();
    }

    private boolean allowed(String permission) {
        return requireContext().checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED;
    }

    @Override public void onResume() { super.onResume(); refresh(); }

    @SuppressLint("MissingPermission")
    private void refresh() {
        stopListening();
        ui.visualization.setVisibility(View.GONE);
        map.map.clearPosition();
        if (!allowed(COARSE) && !allowed(FINE)) {
            ui.reading.setText(R.string.gps_permission_needed);
            ui.detail.setText(R.string.gps_permission_guide);
            action("Autorizar localização", () -> permission.launch(new String[]{FINE, COARSE}));
            return;
        }
        action("Atualizar localização", this::refresh);
        String provider = null;
        if (allowed(FINE) && manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) provider = LocationManager.GPS_PROVIDER;
        else if (manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) provider = LocationManager.NETWORK_PROVIDER;
        if (provider == null) {
            ui.reading.setText(R.string.gps_no_provider);
            ui.detail.setText(R.string.gps_enable_provider);
            return;
        }
        ui.reading.setText(R.string.no_value);
        setLoading(R.string.gps_waiting);
        ui.detail.setText(provider.equals(LocationManager.GPS_PROVIDER) ? "Fonte: GPS · procure um local com céu aberto." : "Fonte: rede · posição estimada.");
        try {
            manager.requestLocationUpdates(provider, 1000, 0, this, Looper.getMainLooper());
            listening = true;
            handler.postDelayed(timeout, 30000);
        } catch (SecurityException | IllegalArgumentException e) {
            setLoading(0);
            ui.reading.setText(R.string.gps_unavailable);
        }
    }

    @Override public void onLocationChanged(Location fix) {
        if (ui == null || !listening) return;
        handler.removeCallbacks(timeout);
        setLoading(0);
        ui.reading.setText(String.format(Locale.getDefault(), "%.5f°, %.5f°", fix.getLatitude(), fix.getLongitude()));
        ui.visualization.setVisibility(View.VISIBLE);
        map.map.position(fix.getLatitude(), fix.getLongitude());
        String source = LocationManager.GPS_PROVIDER.equals(fix.getProvider()) ? "GPS" : "Rede";
        ui.detail.setText(String.format(Locale.getDefault(), "Latitude, longitude\nFonte: %s\nPrecisão estimada: %s",
                source, fix.hasAccuracy() ? Math.round(fix.getAccuracy()) + " m" : "indisponível"));
    }

    @Override public void onProviderDisabled(String provider) { if (isResumed()) refresh(); }
    @Override public void onProviderEnabled(String provider) { if (isResumed()) refresh(); }
    @Override public void onStatusChanged(String provider, int status, Bundle extras) { }
    private void stopListening() {
        handler.removeCallbacks(timeout);
        setLoading(0);
        if (listening) manager.removeUpdates(this);
        listening = false;
    }

    @Override public void onPause() { stopListening(); super.onPause(); }
}
