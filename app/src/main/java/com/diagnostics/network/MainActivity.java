package com.diagnostics.network;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.diagnostics.network.model.NetworkEvent;
import com.diagnostics.network.model.PingResult;
import com.diagnostics.network.service.NetworkMonitor;
import com.diagnostics.network.service.PingService;
import com.diagnostics.network.utils.Logger;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Main Activity - Network Diagnostics Tool
 * Demonstrates multi-threading with ExecutorService, real-time charting, and
 * network monitoring
 */
public class MainActivity extends AppCompatActivity {

    // UI Components
    private TextView networkTypeText;
    private TextView statusIndicator;
    private TextView serverText;
    private TextView currentLatencyText;
    private TextView avgLatencyText;
    private TextView minLatencyText;
    private TextView maxLatencyText;
    private LineChart latencyChart;
    private RecyclerView eventLogRecyclerView;
    private FloatingActionButton fab;

    // Services
    private PingService pingService;
    private NetworkMonitor networkMonitor;

    // Event Log Adapter
    private EventLogAdapter eventLogAdapter;

    // Statistics
    private final Queue<Long> latencyHistory = new LinkedList<>();
    private static final int MAX_HISTORY_SIZE = 60;
    private long minLatency = Long.MAX_VALUE;
    private long maxLatency = 0;
    private long totalLatency = 0;
    private int pingCount = 0;

    // Chart data
    private final ArrayList<Entry> chartEntries = new ArrayList<>();
    private int chartIndex = 0;

    private final Logger logger = Logger.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeViews();
        initializeServices();
        setupChart();
        setupRecyclerView();
        setupFAB();
        observeData();
    }

    private void initializeViews() {
        networkTypeText = findViewById(R.id.networkTypeText);
        statusIndicator = findViewById(R.id.statusIndicator);
        serverText = findViewById(R.id.serverText);
        currentLatencyText = findViewById(R.id.currentLatencyText);
        avgLatencyText = findViewById(R.id.avgLatencyText);
        minLatencyText = findViewById(R.id.minLatencyText);
        maxLatencyText = findViewById(R.id.maxLatencyText);
        latencyChart = findViewById(R.id.latencyChart);
        eventLogRecyclerView = findViewById(R.id.eventLogRecyclerView);
        fab = findViewById(R.id.fab);
    }

    private void initializeServices() {
        pingService = new PingService();
        networkMonitor = new NetworkMonitor(this);

        String server = pingService.getTargetServer();
        serverText.setText(getString(R.string.server_label) + " " + server);
    }

    private void setupChart() {
        // Configure chart appearance
        latencyChart.getDescription().setEnabled(false);
        latencyChart.setTouchEnabled(false);
        latencyChart.setDragEnabled(false);
        latencyChart.setScaleEnabled(false);
        latencyChart.setPinchZoom(false);
        latencyChart.setDrawGridBackground(false);
        latencyChart.setBackgroundColor(Color.WHITE);

        // Configure X axis
        XAxis xAxis = latencyChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);
        xAxis.setTextColor(getColor(R.color.text_secondary));

        // Configure Y axis
        YAxis leftAxis = latencyChart.getAxisLeft();
        leftAxis.setTextColor(getColor(R.color.text_secondary));
        leftAxis.setAxisMinimum(0f);
        leftAxis.setDrawGridLines(true);
        leftAxis.setGridColor(getColor(R.color.text_hint));

        YAxis rightAxis = latencyChart.getAxisRight();
        rightAxis.setEnabled(false);

        // Initialize with empty data
        LineDataSet dataSet = new LineDataSet(chartEntries, "Latency (ms)");
        configureDataSet(dataSet);

        LineData lineData = new LineData(dataSet);
        latencyChart.setData(lineData);
        latencyChart.invalidate();
    }

    private void configureDataSet(LineDataSet dataSet) {
        dataSet.setColor(getColor(R.color.primary));
        dataSet.setCircleColor(getColor(R.color.primary));
        dataSet.setLineWidth(2f);
        dataSet.setCircleRadius(3f);
        dataSet.setDrawCircleHole(false);
        dataSet.setValueTextSize(0f); // Hide values on points
        dataSet.setDrawFilled(true);
        dataSet.setFillColor(getColor(R.color.primary));
        dataSet.setFillAlpha(50);
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        dataSet.setCubicIntensity(0.2f);
    }

    private void setupRecyclerView() {
        eventLogAdapter = new EventLogAdapter();
        eventLogRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        eventLogRecyclerView.setAdapter(eventLogAdapter);

        // Load existing events
        eventLogAdapter.updateEvents(logger.getEventLog());
    }

    private void setupFAB() {
        fab.setOnClickListener(v -> toggleMonitoring());
    }

    private void observeData() {
        // Observe ping results
        pingService.getPingResultLiveData().observe(this, this::onPingResult);

        // Observe network type changes
        networkMonitor.getNetworkTypeLiveData().observe(this, this::onNetworkTypeChanged);

        // Observe network events
        networkMonitor.getNetworkEventLiveData().observe(this, this::onNetworkEvent);
    }

    private void onPingResult(PingResult result) {
        if (result == null)
            return;

        long latency = result.getLatency();

        // Update current latency
        if (result.isSuccess()) {
            currentLatencyText.setText(latency + " ms");
            currentLatencyText.setTextColor(getLatencyColor(latency));
        } else {
            currentLatencyText.setText(getString(R.string.ping_timeout));
            currentLatencyText.setTextColor(getColor(R.color.error));
        }

        // Update statistics
        updateStatistics(latency, result.isSuccess());

        // Update chart
        updateChart(latency);
    }

    private void updateStatistics(long latency, boolean success) {
        if (!success)
            return;

        latencyHistory.offer(latency);
        if (latencyHistory.size() > MAX_HISTORY_SIZE) {
            latencyHistory.poll();
        }

        minLatency = Math.min(minLatency, latency);
        maxLatency = Math.max(maxLatency, latency);
        totalLatency += latency;
        pingCount++;

        long avgLatency = totalLatency / pingCount;

        avgLatencyText.setText(avgLatency + " ms");
        minLatencyText.setText(minLatency + " ms");
        maxLatencyText.setText(maxLatency + " ms");
    }

    private void updateChart(long latency) {
        chartEntries.add(new Entry(chartIndex++, latency));

        // Keep only last 60 entries
        if (chartEntries.size() > MAX_HISTORY_SIZE) {
            chartEntries.remove(0);
            // Reindex entries
            for (int i = 0; i < chartEntries.size(); i++) {
                Entry entry = chartEntries.get(i);
                chartEntries.set(i, new Entry(i, entry.getY()));
            }
            chartIndex = chartEntries.size();
        }

        // Update chart data
        LineDataSet dataSet = new LineDataSet(new ArrayList<>(chartEntries), "Latency (ms)");
        configureDataSet(dataSet);

        latencyChart.setData(new LineData(dataSet));
        latencyChart.notifyDataSetChanged();
        latencyChart.invalidate();
    }

    private void onNetworkTypeChanged(String networkType) {
        networkTypeText.setText(networkType);

        int color;
        switch (networkType) {
            case "WiFi":
                color = getColor(R.color.wifi_color);
                break;
            case "Mobile Data":
                color = getColor(R.color.mobile_color);
                break;
            default:
                color = getColor(R.color.disconnected_color);
        }

        networkTypeText.setTextColor(color);
        statusIndicator.setTextColor(color);
    }

    private void onNetworkEvent(NetworkEvent event) {
        if (event == null)
            return;

        eventLogAdapter.addEvent(event);
        eventLogRecyclerView.smoothScrollToPosition(0);
    }

    private void toggleMonitoring() {
        if (pingService.isRunning()) {
            stopMonitoring();
        } else {
            startMonitoring();
        }
    }

    private void startMonitoring() {
        pingService.startPinging();
        networkMonitor.startMonitoring();

        fab.setImageResource(android.R.drawable.ic_media_pause);
        statusIndicator.setTextColor(getColor(R.color.success));

        // Add event to log
        NetworkEvent event = new NetworkEvent(
                System.currentTimeMillis(),
                NetworkEvent.EventType.NETWORK_CHANGED,
                "Monitoring started");
        logger.logEvent(event);
        eventLogAdapter.addEvent(event);
    }

    private void stopMonitoring() {
        pingService.stopPinging();
        networkMonitor.stopMonitoring();

        fab.setImageResource(android.R.drawable.ic_media_play);
        statusIndicator.setTextColor(getColor(R.color.disconnected_color));

        // Add event to log
        NetworkEvent event = new NetworkEvent(
                System.currentTimeMillis(),
                NetworkEvent.EventType.NETWORK_CHANGED,
                "Monitoring stopped");
        logger.logEvent(event);
        eventLogAdapter.addEvent(event);
    }

    private int getLatencyColor(long latency) {
        if (latency < 50) {
            return getColor(R.color.success); // Green
        } else if (latency < 100) {
            return getColor(R.color.warning); // Yellow
        } else {
            return getColor(R.color.error); // Red
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_clear_log) {
            logger.clearLog();
            eventLogAdapter.updateEvents(new ArrayList<>());
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopMonitoring();
    }
}
