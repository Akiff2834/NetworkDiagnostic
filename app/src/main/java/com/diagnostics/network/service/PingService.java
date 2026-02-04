package com.diagnostics.network.service;

import android.os.Handler;
import android.os.Looper;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.diagnostics.network.model.NetworkEvent;
import com.diagnostics.network.model.PingResult;
import com.diagnostics.network.utils.Logger;

import java.net.InetAddress;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Service class for performing continuous ping operations in background
 * Uses ExecutorService for multi-threading to prevent UI blocking
 */
public class PingService {
    private static final String DEFAULT_SERVER = "www.google.com";
    private static final int PING_INTERVAL_MS = 1000; // 1 second
    private static final int PING_TIMEOUT_MS = 2000; // 2 seconds

    private final MutableLiveData<PingResult> pingResultLiveData = new MutableLiveData<>();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Logger logger = Logger.getInstance();

    private ScheduledExecutorService executorService;
    private final AtomicBoolean isRunning = new AtomicBoolean(false);
    private String targetServer = DEFAULT_SERVER;

    private int consecutiveFailures = 0;
    private static final int PACKET_LOSS_THRESHOLD = 3;

    public PingService() {
        // Constructor
    }

    /**
     * Start continuous ping monitoring
     */
    public void startPinging() {
        if (isRunning.get()) {
            logger.logInfo("Ping service already running");
            return;
        }

        isRunning.set(true);
        executorService = Executors.newSingleThreadScheduledExecutor();

        logger.logInfo("Starting ping service to " + targetServer);

        executorService.scheduleAtFixedRate(() -> {
            try {
                performPing();
            } catch (Exception e) {
                logger.logError("Error during ping", e);
            }
        }, 0, PING_INTERVAL_MS, TimeUnit.MILLISECONDS);
    }

    /**
     * Stop ping monitoring
     */
    public void stopPinging() {
        if (!isRunning.get()) {
            return;
        }

        isRunning.set(false);

        if (executorService != null) {
            executorService.shutdown();
            try {
                if (!executorService.awaitTermination(2, TimeUnit.SECONDS)) {
                    executorService.shutdownNow();
                }
            } catch (InterruptedException e) {
                executorService.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }

        logger.logInfo("Ping service stopped");
    }

    /**
     * Perform a single ping operation using HTTP connection
     * (InetAddress.isReachable doesn't work on Android emulators without root)
     */
    private void performPing() {
        long startTime = System.currentTimeMillis();
        boolean success = false;
        long latency = 0;

        try {
            // Use HTTP HEAD request to Google DNS or a reliable server
            java.net.URL url = new java.net.URL("https://" + targetServer);
            java.net.HttpURLConnection connection = (java.net.HttpURLConnection) url.openConnection();
            connection.setRequestMethod("HEAD");
            connection.setConnectTimeout(PING_TIMEOUT_MS);
            connection.setReadTimeout(PING_TIMEOUT_MS);

            connection.connect();
            int responseCode = connection.getResponseCode();
            latency = System.currentTimeMillis() - startTime;

            // Consider 200-399 as success
            success = (responseCode >= 200 && responseCode < 400);
            connection.disconnect();

            if (!success) {
                consecutiveFailures++;
                if (consecutiveFailures >= PACKET_LOSS_THRESHOLD) {
                    notifyPacketLoss();
                }
            } else {
                if (consecutiveFailures > 0) {
                    // Connection restored
                    NetworkEvent event = new NetworkEvent(
                            System.currentTimeMillis(),
                            NetworkEvent.EventType.CONNECTION_RESTORED,
                            "Connection restored after " + consecutiveFailures + " failures");
                    logger.logEvent(event);
                }
                consecutiveFailures = 0;
            }

        } catch (java.net.SocketTimeoutException e) {
            latency = PING_TIMEOUT_MS;
            consecutiveFailures++;
            if (consecutiveFailures >= PACKET_LOSS_THRESHOLD) {
                notifyPacketLoss();
            }
        } catch (Exception e) {
            logger.logError("Ping failed", e);
            latency = PING_TIMEOUT_MS;
            consecutiveFailures++;
            if (consecutiveFailures >= PACKET_LOSS_THRESHOLD) {
                notifyPacketLoss();
            }
        }

        final PingResult result = new PingResult(
                System.currentTimeMillis(),
                latency,
                success,
                targetServer);

        // Post result to main thread via LiveData
        mainHandler.post(() -> pingResultLiveData.setValue(result));
    }

    /**
     * Notify about packet loss
     */
    private void notifyPacketLoss() {
        NetworkEvent event = new NetworkEvent(
                System.currentTimeMillis(),
                NetworkEvent.EventType.PACKET_LOSS,
                "Packet loss detected: " + consecutiveFailures + " consecutive failures");
        logger.logEvent(event);
    }

    public LiveData<PingResult> getPingResultLiveData() {
        return pingResultLiveData;
    }

    public boolean isRunning() {
        return isRunning.get();
    }

    public void setTargetServer(String server) {
        this.targetServer = server;
    }

    public String getTargetServer() {
        return targetServer;
    }
}
