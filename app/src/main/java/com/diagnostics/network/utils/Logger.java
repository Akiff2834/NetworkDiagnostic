package com.diagnostics.network.utils;

import android.util.Log;
import com.diagnostics.network.model.NetworkEvent;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Utility class for logging network events and diagnostics
 */
public class Logger {
    private static final String TAG = "NetworkDiagnostics";
    private static final Logger instance = new Logger();
    private final List<NetworkEvent> eventLog = new ArrayList<>();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());

    private Logger() {
    }

    public static Logger getInstance() {
        return instance;
    }

    public void logEvent(NetworkEvent event) {
        synchronized (eventLog) {
            eventLog.add(event);
            Log.i(TAG, formatEvent(event));
        }
    }

    public void logInfo(String message) {
        Log.i(TAG, message);
    }

    public void logError(String message, Throwable throwable) {
        Log.e(TAG, message, throwable);
    }

    public List<NetworkEvent> getEventLog() {
        synchronized (eventLog) {
            return new ArrayList<>(eventLog);
        }
    }

    public void clearLog() {
        synchronized (eventLog) {
            eventLog.clear();
        }
    }

    private String formatEvent(NetworkEvent event) {
        String time = dateFormat.format(new Date(event.getTimestamp()));
        return String.format("[%s] %s: %s", time, event.getEventType(), event.getDescription());
    }

    public String formatTimestamp(long timestamp) {
        return dateFormat.format(new Date(timestamp));
    }
}
