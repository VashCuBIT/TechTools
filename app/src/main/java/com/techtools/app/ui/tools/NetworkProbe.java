package com.techtools.app.ui.tools;

import android.net.Network;
import android.os.SystemClock;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Arrays;
import java.util.Random;

/** Short foreground HTTPS test, bound to the network shown on screen. */
final class NetworkProbe {
    interface Listener {
        void latency(double medianMs, double jitterMs);
        void download(double mbps);
        void upload(double mbps);
    }
    private static final int DOWN = 2_000_000, UP = 500_000;
    private final Network network;
    private volatile boolean cancelled;
    private volatile HttpURLConnection active;

    NetworkProbe(Network network) { this.network = network; }

    void cancel() {
        cancelled = true;
        HttpURLConnection connection = active;
        if (connection != null) connection.disconnect();
    }

    private void check() throws IOException {
        if (cancelled || Thread.currentThread().isInterrupted()) throw new IOException("Cancelled");
    }

    void run(Listener listener) throws IOException {
        byte[] buffer = new byte[16384];
        new Random().nextBytes(buffer);
        transfer(0, false, buffer); // Warm DNS and TLS before measuring short HTTP requests.
        double[] times = new double[4];
        double variation = 0;
        for (int i = 0; i < times.length; i++) {
            times[i] = transfer(0, false, buffer);
            if (i > 0) variation += Math.abs(times[i] - times[i-1]);
        }
        Arrays.sort(times);
        listener.latency((times[1] + times[2]) / 2, variation / (times.length - 1));
        listener.download(mbps(DOWN, transfer(DOWN, false, buffer)));
        new Random().nextBytes(buffer);
        listener.upload(mbps(UP, transfer(UP, true, buffer)));
    }

    static double mbps(int bytes, double elapsedMs) { return bytes * 0.008 / elapsedMs; }

    private double transfer(int bytes, boolean upload, byte[] buffer) throws IOException {
        check();
        String path = upload ? "__up" : "__down?bytes=" + bytes;
        HttpURLConnection connection = (HttpURLConnection) network.openConnection(new URL("https://speed.cloudflare.com/" + path));
        active = connection;
        try {
            check();
            connection.setUseCaches(false);
            connection.setInstanceFollowRedirects(false);
            connection.setConnectTimeout(6000);
            connection.setReadTimeout(8000);
            connection.setRequestProperty("Accept-Encoding", "identity");
            long start = SystemClock.elapsedRealtimeNanos();
            if (upload) {
                connection.setRequestMethod("POST");
                connection.setDoOutput(true);
                connection.setFixedLengthStreamingMode(bytes);
                connection.setRequestProperty("Content-Type", "application/octet-stream");
                try (OutputStream out = connection.getOutputStream()) {
                    for (int sent = 0; sent < bytes; sent += buffer.length) {
                        check();
                        out.write(buffer, 0, Math.min(buffer.length, bytes - sent));
                    }
                }
            }
            if (connection.getResponseCode() != 200) throw new IOException("HTTP " + connection.getResponseCode());
            long count = 0;
            try (InputStream in = connection.getInputStream()) {
                int read;
                while ((read = in.read(buffer)) != -1) {
                    count += read;
                    check();
                    if (count > (upload ? 16384 : bytes)) throw new IOException("Unexpected response");
                }
            }
            if (!upload && count != bytes) throw new IOException("Incomplete response");
            return Math.max(0.001, (SystemClock.elapsedRealtimeNanos() - start) / 1_000_000.0);
        } finally {
            connection.disconnect();
            active = null;
        }
    }
}
