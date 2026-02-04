package com.diagnostics.network.model;

/**
 * Model class representing a single ping result
 */
public class PingResult {
    private long timestamp;
    private long latency; // in milliseconds
    private boolean success;
    private String serverAddress;

    public PingResult(long timestamp, long latency, boolean success, String serverAddress) {
        this.timestamp = timestamp;
        this.latency = latency;
        this.success = success;
        this.serverAddress = serverAddress;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public long getLatency() {
        return latency;
    }

    public void setLatency(long latency) {
        this.latency = latency;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getServerAddress() {
        return serverAddress;
    }

    public void setServerAddress(String serverAddress) {
        this.serverAddress = serverAddress;
    }

    @Override
    public String toString() {
        return "PingResult{" +
                "timestamp=" + timestamp +
                ", latency=" + latency +
                ", success=" + success +
                ", serverAddress='" + serverAddress + '\'' +
                '}';
    }
}
