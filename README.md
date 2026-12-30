# Video Live Streaming & Watch Party App (Android)

An Android application built with Kotlin and Jetpack ExoPlayer designed for synchronized video live streaming and watch-party experiences over WebSockets.

## 🚀 Features

- **Synchronized Video Playback (Watch Party):** Real-time playback synchronization across multiple clients using WebSockets.
- **HLS Streaming Support:** Powered by Google ExoPlayer (`2.13.2`) with `HlsMediaSource` for seamless HTTP Live Streaming.
- **Drift & Tolerance Correction:** Automatically detects time drift between clients via heartbeat messages and adjusts playback position when exceeding tolerance thresholds.
- **WebSocket Command Handling:** Responds dynamically to server-driven events:
  - `connect`: Initializes playback stream URL and starting position.
  - `start`: Starts playback at the synchronized timestamp.
  - `heartbeat`: Periodically checks and syncs player position with tolerance checks.
  - `pause` / `resume`: Remote pause and resume control.
  - `disconnect`: Resets/stops playback.
- **Modern Android Architecture:** Utilizes ViewBinding, Kotlin handlers, and robust activity lifecycle management.

---

## 🛠️ Tech Stack & Dependencies

- **Language:** Kotlin
- **Min SDK:** 21 | **Target / Compile SDK:** 30
- **Media Player:** [ExoPlayer v2.13.2](https://github.com/google/ExoPlayer) (`com.google.android.exoplayer:exoplayer`)
- **WebSockets:** `tech.gusavila92:java-android-websocket-client:1.2.2`
- **Networking & Serialization:** OkHttp (`3.12.1`), Gson (`2.8.5`), Retrofit
- **UI:** Android XML Layouts with ViewBinding (`ActivityVideoPlayerBinding`)

---

## 📁 Code Structure

```text
com.party/
│
├── VideoPlayerActivity.kt      # Main activity handling ExoPlayer lifecycle & WebSocket synchronization
└── utils/
    ├── StringUtils.java        # String utility helpers
    └── ToastUtils.java         # Toast message helper
```

### Layouts & Resources (`res/`)
- `res/layout/activity_video_player.xml`: Player UI containing ExoPlayer's `PlayerView`.
- `res/values/`: Styles (`PlayerTheme`), colors, and strings.

---

## 🔌 WebSocket Protocol & Commands

The client connects to the WebSocket server (`ws://65.0.103.174:8000/`) and sends an initial JSON payload on connection:
```json
{
  "userId": 12345,
  "channelId": "channel 1",
  "action": "connect"
}
```

### Server Commands Handled:
1. **`connect`**: Receives `playbackUrl` and `currentPosition`, initializes ExoPlayer with HLS source, and plays.
2. **`start`**: Seeks to the target position and starts playback.
3. **`heartbeat`**: Receives server timestamp/position; if the absolute time difference exceeds `toleranceLevel` (5 seconds), the player automatically seeks to match the server position.
4. **`pause`**: Pauses playback at the specified position.
5. **`resume`**: Resumes playback at the specified position.
6. **`disconnect`**: Halts playback and resets state.

---

## ⚙️ Setup & Running

1. Clone the repository:
   ```bash
   git clone https://github.com/your-username/VideoLiveStreaming.git
   ```
2. Open the project in [Android Studio](https://developer.android.com/studio).
3. Ensure you have an internet connection (the app requires internet permission and connects to the WebSocket server).
4. Run the app on an Android emulator or physical device (API 21+).
