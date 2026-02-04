package com.diagnostics.network.service;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.diagnostics.network.model.NetworkEvent;
import com.diagnostics.network.utils.Logger;

/**
 * Service class for monitoring network state changes (WiFi ↔ 4G)
 * Uses ConnectivityManager.NetworkCallback for event-driven updates
 */
public class NetworkMonitor {
    private final Context context;
    private final ConnectivityManager connectivityManager;
    private final MutableLiveData<String> networkTypeLiveData = new MutableLiveData<>();
    private final MutableLiveData<NetworkEvent> networkEventLiveData = new MutableLiveData<>();
    private final Logger logger = Logger.getInstance();

    private NetworkCallback networkCallback;
    private String currentNetworkType = "Unknown";
    private boolean isMonitoring = false;

    public NetworkMonitor(Context context) {
        this.context = context;
        this.connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        initializeCurrentNetwork();
    }

    /**
     * Initialize current network state
     */
    private void initializeCurrentNetwork() {
        currentNetworkType = getCurrentNetworkType();
        networkTypeLiveData.postValue(currentNetworkType);
    }

    /**
     * Start monitoring network changes
     */
    public void startMonitoring() {
        if (isMonitoring) {
            return;
        }

        isMonitoring = true;
        networkCallback = new NetworkCallback();

        NetworkRequest networkRequest = new NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build();

        connectivityManager.registerNetworkCallback(networkRequest, networkCallback);
        logger.logInfo("Network monitoring started");
    }

    /**
     * Stop monitoring network changes
     */
    public void stopMonitoring() {
        if (!isMonitoring || networkCallback == null) {
            return;
        }

        isMonitoring = false;
        connectivityManager.unregisterNetworkCallback(networkCallback);
        logger.logInfo("Network monitoring stopped");
    }

    /**
     * Get current network type
     */
    private String getCurrentNetworkType() {
        Network network = connectivityManager.getActiveNetwork();
        if (network == null) {
            return "None";
        }

        NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(network);
        if (capabilities == null) {
            return "Unknown";
        }

        if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
            return "WiFi";
        } else if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
            return "Mobile Data";
        } else if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) {
            return "Ethernet";
        }

        return "Other";
    }

    /**
     * NetworkCallback for monitoring network changes
     */
    private class NetworkCallback extends ConnectivityManager.NetworkCallback {
        @Override
        public void onAvailable(@NonNull Network network) {
            String newNetworkType = getCurrentNetworkType();
            handleNetworkChange(newNetworkType);
        }

        @Override
        public void onLost(@NonNull Network network) {
            String oldType = currentNetworkType;
            currentNetworkType = "None";
            networkTypeLiveData.postValue(currentNetworkType);

            NetworkEvent event = new NetworkEvent(
                    System.currentTimeMillis(),
                    NetworkEvent.EventType.CONNECTION_LOST,
                    "Network connection lost: " + oldType);
            logger.logEvent(event);
            networkEventLiveData.postValue(event);
        }

        @Override
        public void onCapabilitiesChanged(@NonNull Network network,
                @NonNull NetworkCapabilities networkCapabilities) {
            String newNetworkType = getCurrentNetworkType();
            handleNetworkChange(newNetworkType);
        }
    }

    /**
     * Handle network type change
     */
    private void handleNetworkChange(String newNetworkType) {
        if (!newNetworkType.equals(currentNetworkType) && !currentNetworkType.equals("Unknown")) {
            // Network type changed
            NetworkEvent event = new NetworkEvent(
                    System.currentTimeMillis(),
                    NetworkEvent.EventType.NETWORK_CHANGED,
                    currentNetworkType,
                    newNetworkType,
                    0);

            logger.logEvent(event);
            networkEventLiveData.postValue(event);
        }

        currentNetworkType = newNetworkType;
        networkTypeLiveData.postValue(currentNetworkType);
    }

    public LiveData<String> getNetworkTypeLiveData() {
        return networkTypeLiveData;
    }

    public LiveData<NetworkEvent> getNetworkEventLiveData() {
        return networkEventLiveData;
    }

    public String getNetworkType() {
        return currentNetworkType;
    }

    public boolean isMonitoring() {
        return isMonitoring;
    }
}
