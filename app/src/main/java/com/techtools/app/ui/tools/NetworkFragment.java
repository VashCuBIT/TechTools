package com.techtools.app.ui.tools;

import com.techtools.app.R;

import android.net.ConnectivityManager;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import com.techtools.app.databinding.NetworkDashboardBinding;
import java.io.IOException;
import java.util.Locale;
import java.util.Objects;
import android.net.LinkAddress;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;

public final class NetworkFragment extends InstrumentFragment {
    private ConnectivityManager manager;
    private NetworkDashboardBinding dashboard;
    private Network shownNetwork;
    private NetworkProbe active;
    private String connectionDetails = "";
    private int failedSpeeds;
    private boolean receivedDownload, receivedUpload;
    private String stability = "";
    private double downloadRate, uploadRate, gaugeMax;
    private String outcome = "";
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Runnable deadline = () -> finish(receivedDownload && receivedUpload && failedSpeeds == 0 ? R.string.probe_complete : R.string.probe_timeout);
    private final ConnectivityManager.NetworkCallback changes = new ConnectivityManager.NetworkCallback() {
        @Override public void onAvailable(Network network) { refresh(); }
        @Override public void onLost(Network network) { refresh(); }
        @Override public void onCapabilitiesChanged(Network network, NetworkCapabilities caps) { refresh(); }
        @Override public void onLinkPropertiesChanged(Network network, LinkProperties link) { refresh(); }
    };

    @Override protected void configure() {
        manager = requireContext().getSystemService(ConnectivityManager.class);
        dashboard = NetworkDashboardBinding.inflate(getLayoutInflater(), ui.visualization, true);
        ui.visualization.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
        ui.visualization.setVisibility(View.VISIBLE);
        // Keep the test controls above the interface, IP and DNS details.
        ui.panel.removeView(ui.action);
        ui.panel.addView(ui.action, ui.panel.indexOfChild(ui.detail));
        clearMetrics();
        shownNetwork = null;
        outcome = "";
        action(getString(R.string.probe_start), this::startProbe);
    }

    @Override public void onResume() {
        super.onResume();
        manager.registerDefaultNetworkCallback(changes, main);
        refresh();
    }

    @Override public void onPause() {
        manager.unregisterNetworkCallback(changes);
        if (active != null) finish(R.string.probe_cancelled);
        super.onPause();
    }

    @Override public void onDestroyView() { dashboard = null; super.onDestroyView(); }

    private void clearMetrics() {
        stability = "";
        downloadRate = uploadRate = 0;
        gaugeMax = 10;
        drawMeters();
        dashboard.latency.setText(R.string.no_value);
        dashboard.jitter.setText(R.string.no_value);
        dashboard.download.setText(R.string.no_value);
        dashboard.upload.setText(R.string.no_value);
    }

    private void displayRate(boolean upload, double rate) {
        if (upload) uploadRate = rate;
        else downloadRate = rate;
        while (rate > gaugeMax) gaugeMax *= 2;
        (upload ? dashboard.upload : dashboard.download).setText(format(rate, "Mbps"));
        drawMeters();
    }

    private void drawMeters() {
        dashboard.downloadMeter.setProgress((int) Math.round(1000 * downloadRate / gaugeMax), true);
        dashboard.uploadMeter.setProgress((int) Math.round(1000 * uploadRate / gaugeMax), true);
        dashboard.meterScale.setText(getString(R.string.meter_scale, gaugeMax));
    }

    private void startProbe() {
        refresh();
        if (shownNetwork == null || active != null) return;
        NetworkProbe probe = new NetworkProbe(shownNetwork);
        active = probe;
        failedSpeeds = 0;
        receivedDownload = receivedUpload = false;
        clearMetrics();
        outcome = "";
        showDetails();
        setLoading(R.string.probe_latency);
        action(getString(R.string.probe_cancel), () -> finish(R.string.probe_cancelled));
        main.postDelayed(deadline, NetworkProbe.LIMIT_MS);
        new Thread(() -> {
            try {
                probe.run(new NetworkProbe.Listener() {
                    public void sample(int seconds, int successes, int failures, double median, double jitter,
                                       double min, double max) {
                        postIfCurrent(probe, () -> {
                            if (successes > 0) dashboard.latency.setText(format(median, "ms"));
                            if (Double.isFinite(jitter)) dashboard.jitter.setText(format(jitter, "ms"));
                            stability = getString(R.string.monitor_counts, successes, failures);
                            if (successes > 0) stability += "\n" + getString(R.string.monitor_range, min, max);
                            showDetails();
                        });
                    }
                    public void speed(boolean upload, double rate) {
                        postIfCurrent(probe, () -> displayRate(upload, rate));
                    }
                    public void measuringSpeed() {
                        postIfCurrent(probe, () -> setLoading(R.string.probe_parallel));
                    }
                    public void failed(boolean upload) {
                        postIfCurrent(probe, () -> {
                            if (++failedSpeeds == 2) finish(R.string.probe_failed);
                        });
                    }
                    public void roundCompleted(boolean upload, double rate) {
                        postIfCurrent(probe, () -> {
                            if (upload) receivedUpload = true;
                            else receivedDownload = true;
                            displayRate(upload, rate);
                        });
                    }
                });
            } catch (IOException | RuntimeException e) {
                postIfCurrent(probe, () -> finish(R.string.probe_failed));
            }
        }, "TechTools-network").start();
    }

    private static String format(double value, String unit) {
        return String.format(Locale.getDefault(), "%.1f %s", value, unit);
    }

    private void postIfCurrent(NetworkProbe probe, Runnable update) {
        main.post(() -> { if (ui != null && active == probe) update.run(); });
    }

    private void finish(int message) {
        main.removeCallbacks(deadline);
        if (active != null) active.cancel();
        active = null;
        setLoading(0);
        outcome = message == 0 ? "" : getString(message);
        action(getString(R.string.probe_start), this::startProbe);
        showDetails();
    }

    private void showDetails() {
        String note = getString(R.string.probe_note);
        ui.detail.setText((outcome.isEmpty() ? "" : outcome + "\n\n") + (stability.isEmpty() ? "" : stability + "\n\n") + note + "\n\n" + connectionDetails);
    }

    private void refresh() {
        if (ui == null || !isResumed()) return;
        Network network = manager.getActiveNetwork();
        NetworkCapabilities caps = manager.getNetworkCapabilities(network);
        if (!Objects.equals(shownNetwork, network)) {
            if (active != null) finish(R.string.probe_cancelled);
            shownNetwork = network;
            clearMetrics();
            outcome = "";
        }
        ui.action.setEnabled(caps != null);
        if (caps == null) {
            ui.reading.setText(R.string.network_offline);
            ui.detail.setText(R.string.network_reconnect);
            return;
        }
        List<String> types = new ArrayList<>();
        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) types.add("Wi-Fi");
        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) types.add("Dados móveis");
        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) types.add("Ethernet");
        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) types.add("VPN");
        ui.reading.setText(types.isEmpty() ? "Rede ativa" : String.join(" · ", types));
        StringBuilder details = new StringBuilder(caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                ? "Internet validada pelo Android" : "Acesso à internet sem confirmação");
        LinkProperties link = manager.getLinkProperties(network);
        if (link != null) {
            details.append("\n\nInterface: ").append(link.getInterfaceName());
            for (LinkAddress ip : link.getLinkAddresses()) details.append("\nIP: ").append(ip);
            for (InetAddress dns : link.getDnsServers()) details.append("\nDNS: ").append(dns.getHostAddress());
        }
        connectionDetails = details.toString();
        showDetails();
    }
}
