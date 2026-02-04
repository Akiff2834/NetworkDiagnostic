package com.diagnostics.network.model;

/**
 * Model class representing a network event (like network type change or packet
 * loss)
 */
public class NetworkEvent {
    public enum EventType {
        NETWORK_CHANGED,
        PACKET_LOSS,
        CONNECTION_LOST,
        CONNECTION_RESTORED
    }

    private long timestamp;
    private EventType eventType;
    private String fromNetwork;
    private String toNetwork;
    private int packetLossCount;
    private String description;

    public NetworkEvent(long timestamp, EventType eventType, String description) {
        this.timestamp = timestamp;
        this.eventType = eventType;
        this.description = description;
        this.packetLossCount = 0;
    }

    public NetworkEvent(long timestamp, EventType eventType, String fromNetwork,
            String toNetwork, int packetLossCount) {
        this.timestamp = timestamp;
        this.eventType = eventType;
        this.fromNetwork = fromNetwork;
        this.toNetwork = toNetwork;
        this.packetLossCount = packetLossCount;
        this.description = "Network changed: " + fromNetwork + " → " + toNetwork;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public EventType getEventType() {
        return eventType;
    }

    public String getFromNetwork() {
        return fromNetwork;
    }

    public String getToNetwork() {
        return toNetwork;
    }

    public int getPacketLossCount() {
        return packetLossCount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "NetworkEvent{" +
                "timestamp=" + timestamp +
                ", eventType=" + eventType +
                ", description='" + description + '\'' +
                '}';
    }
}
