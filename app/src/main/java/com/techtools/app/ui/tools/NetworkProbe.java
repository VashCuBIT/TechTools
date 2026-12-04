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

/** Foreground HTTPS test, bound to the network shown on screen. */
final class NetworkProbe {
    interface Listener {
        void sample(int seconds, int successes, int failures, double median, double jitter, double min, double max);
        void measuringSpeed();
        void failed(boolean upload);
        void speed(boolean upload, double mbps);
        void roundCompleted(boolean upload, double mbps);
    }
    private static final int DOWN = 500_000, UP = 125_000;
    private final Network network;
    private volatile boolean cancelled;
    static final int LIMIT_MS = 15_000;
    private final long end = SystemClock.elapsedRealtime() + LIMIT_MS;
    private final java.util.Set<HttpURLConnection> connections = java.util.concurrent.ConcurrentHashMap.newKeySet();

    NetworkProbe(Network network) { this.network = network; }

    void cancel() {
        cancelled = true;
        // Some Android transports block in disconnect. Release them off the UI thread.
        new Thread(() -> {
            for (HttpURLConnection connection : connections) connection.disconnect();
        }, "TechTools-close").start();
    }

    private void check() throws IOException {
        if (SystemClock.elapsedRealtime() >= end || cancelled || Thread.currentThread().isInterrupted()) throw new IOException("Cancelled");
    }

    void run(Listener listener) throws IOException {
        monitor(listener, new byte[1024]);
        check();
        listener.measuringSpeed();
        new Thread(() -> measureSpeed(listener, false), "TechTools-download").start();
        new Thread(() -> measureSpeed(listener, true), "TechTools-upload").start();
    }

    private void measureSpeed(Listener listener, boolean upload) {
        try {
            byte[] buffer = new byte[16384];
            if (upload) new Random().nextBytes(buffer);
            int bytes = upload ? UP : DOWN;
            while (!cancelled && SystemClock.elapsedRealtime() < end) {
                long started = SystemClock.elapsedRealtime();
                double elapsed = transfer(bytes, upload, buffer, listener);
                listener.roundCompleted(upload, mbps(bytes, elapsed));
                long next = Math.min(end, started + 1250);
                long wait = next - SystemClock.elapsedRealtime();
                if (wait > 0) SystemClock.sleep(wait);
            }
        } catch (IOException | RuntimeException e) {
            if (!cancelled && SystemClock.elapsedRealtime() < end) listener.failed(upload);
        }
    }

    private void monitor(Listener listener, byte[] buffer) throws IOException {
        final int intervalMs = 500;
        double[] samples = new double[5];
        int successes = 0, failures = 0, pairs = 0;
        double variation = 0, previous = Double.NaN;
        long start = SystemClock.elapsedRealtime();
        long latencyEnd = start + 3000;
        while (SystemClock.elapsedRealtime() < latencyEnd && successes + failures < samples.length) {
            long next = Math.min(latencyEnd, SystemClock.elapsedRealtime() + intervalMs);
            try {
                double sample = transfer(0, false, buffer, null);
                samples[successes++] = sample;
                if (Double.isFinite(previous)) {
                    variation += Math.abs(sample - previous);
                    pairs++;
                }
                previous = sample;
            } catch (IOException e) {
                check();
                failures++;
                previous = Double.NaN;
            }
            double[] sorted = Arrays.copyOf(samples, successes);
            Arrays.sort(sorted);
            double median = successes == 0 ? Double.NaN :
                    (sorted[(successes - 1) / 2] + sorted[successes / 2]) / 2;
            listener.sample((int) Math.min(15, (SystemClock.elapsedRealtime() - start) / 1000),
                    successes, failures, median, pairs == 0 ? Double.NaN : variation / pairs,
                    successes == 0 ? Double.NaN : sorted[0], successes == 0 ? Double.NaN : sorted[successes - 1]);
            long wait = next - SystemClock.elapsedRealtime();
            if (wait > 0) SystemClock.sleep(wait);
            check();
        }
    }

    static double mbps(int bytes, double elapsedMs) { return bytes * 0.008 / elapsedMs; }

    private static final class RateSampler {
        final Listener listener;
        final boolean upload;
        long lastTime;
        int lastBytes;

        RateSampler(Listener listener, boolean upload, long start) {
            this.listener = listener;
            this.upload = upload;
            this.lastTime = start;
        }

        void record(int count, int total) {
            long now = SystemClock.elapsedRealtimeNanos();
            long interval = now - lastTime;
            if (interval <= 0 || count <= lastBytes || count > total) return;
            if (interval < 150_000_000L && (count != total || lastBytes > 0)) return;
            listener.speed(upload, mbps(count - lastBytes, interval / 1_000_000.0));
            lastTime = now;
            lastBytes = count;
        }
    }

    private double transfer(int bytes, boolean upload, byte[] buffer, Listener listener) throws IOException {
        check();
        String path = upload ? "__up" : "__down?bytes=" + bytes;
        HttpURLConnection connection = (HttpURLConnection) network.openConnection(new URL("https://speed.cloudflare.com/" + path));
        connections.add(connection);
        try {
            check();
            connection.setUseCaches(false);
            connection.setInstanceFollowRedirects(false);
            int remaining = (int) Math.max(1, end - SystemClock.elapsedRealtime());
            connection.setConnectTimeout(Math.min(bytes == 0 ? 900 : 6000, remaining));
            connection.setReadTimeout(Math.min(bytes == 0 ? 900 : 8000, remaining));
            connection.setRequestProperty("Accept-Encoding", "identity");
            long start = SystemClock.elapsedRealtimeNanos();
            RateSampler sampler = listener == null ? null : new RateSampler(listener, upload, start);
            if (upload) {
                connection.setRequestMethod("POST");
                connection.setDoOutput(true);
                connection.setFixedLengthStreamingMode(bytes);
                connection.setRequestProperty("Content-Type", "application/octet-stream");
                try (OutputStream out = connection.getOutputStream()) {
                    for (int sent = 0; sent < bytes; sent += buffer.length) {
                        check();
                        int size = Math.min(buffer.length, bytes - sent);
                        out.write(buffer, 0, size);
                        sampler.record(sent + size, bytes);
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
                    if (!upload && sampler != null) sampler.record((int) count, bytes);
                    if (count > (upload ? 16384 : bytes)) throw new IOException("Unexpected response");
                }
            }
            if (!upload && count != bytes) throw new IOException("Incomplete response");
            return Math.max(0.001, (SystemClock.elapsedRealtimeNanos() - start) / 1_000_000.0);
        } finally {
            connection.disconnect();
            connections.remove(connection);
        }
    }
}
