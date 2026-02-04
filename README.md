# Network Diagnostics Tool

A professional Android application that demonstrates advanced networking, multi-threading, and real-time data visualization capabilities.

## 📸 Screenshot

![Network Diagnostics App](screenshot.png)
*Real-time network latency monitoring with live graph and statistics*

## Features

- **Continuous Latency Monitoring**: Background service that measures connection latency to Google every second
- **Real-Time Graph**: Beautiful MPAndroidChart visualization showing last 60 latency measurements
- **Network State Detection**: Automatic detection of WiFi ↔ Mobile Data transitions
- **Packet Loss Detection**: Intelligently identifies and logs network failures
- **Event Logging**: Complete history of network events with timestamps
- **Live Statistics**: Min/Max/Average latency calculations

## Technical Highlights

### Multi-Threading
- **ScheduledExecutorService**: Non-blocking background network operations
- **LiveData**: Thread-safe communication between service and UI
- **Handler**: Main thread UI updates

### Network Monitoring
- **HttpURLConnection**: HTTP-based latency measurement (Android compatible)
- **ConnectivityManager**: Real-time network state monitoring
- **NetworkCallback**: Event-driven network change detection

### UI/UX
- **Material Design**: Modern card-based interface
- **MPAndroidChart**: Smooth, animated line charts
- **Color-Coded Status**: Visual indicators for network quality
- **RecyclerView**: Efficient event log display

## Project Structure

```
NetworkDiagnostics/
├── service/
│   ├── PingService.java          # Background ping operations
│   └── NetworkMonitor.java       # Network state monitoring
├── model/
│   ├── PingResult.java           # Ping data model
│   └── NetworkEvent.java         # Event data model
├── utils/
│   └── Logger.java               # Logging utility
├── MainActivity.java              # Main UI controller
└── EventLogAdapter.java          # RecyclerView adapter
```

## Dependencies

- MPAndroidChart v3.1.0 - Real-time charting
- AndroidX Lifecycle - LiveData & ViewModel
- Material Components - Modern UI
- RecyclerView - Event log

## Building

Open the project in Android Studio and sync Gradle dependencies. The app requires:
- Min SDK: 24 (Android 7.0)
- Target SDK: 34 (Android 14)
- Compile SDK: 34

## Permissions

- `INTERNET` - Required for ping operations
- `ACCESS_NETWORK_STATE` - Required for network monitoring

## Interview-Ready Concepts

This project demonstrates:
1. **Multi-Threading** - ExecutorService, Handler, LiveData
2. **Android Lifecycle** - Service management, memory leak prevention
3. **Networking** - Low-level operations, state monitoring
4. **Real-Time Visualization** - Efficient chart updates
5. **Event-Driven Programming** - NetworkCallback, StateFlow
6. **Clean Architecture** - Separation of concerns

Perfect for demonstrating Telephony and Networks expertise!
