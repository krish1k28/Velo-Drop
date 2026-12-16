# VeloDrop — Multi-Platform Live Screen & Voice AI Agent

VeloDrop is a Skydive-inspired real-time AI computer-use agent that streams a **continuous live screen video feed** (instead of slow screenshot-decide-act loops) and **live microphone audio** to an AI model via API keys or MCP (Model Context Protocol) connections.

## Platforms Included
1. **Desktop (Windows & macOS)** — `desktop/` (Electron + `desktopCapturer` live video + WebAudio + OS automation)
2. **Android (.apk)** — `android/` (Kotlin + `MediaProjection` live screen stream + `AudioRecord` + AccessibilityService)
3. **iOS** — `ios/` (SwiftUI + `ReplayKit` `RPScreenRecorder` + `AVAudioEngine`)
4. **MCP Server** — `mcp-server/` (Node.js Model Context Protocol server for live screen, audio, cursor, and overlay tools)

---

## Quick Start

### 1. Windows & macOS (Electron Desktop App)
```bash
cd desktop
npm install
npm start
# Build native installers (.exe for Windows, .dmg for macOS):
npm run build:win
npm run build:mac
```

### 2. Android (Build Real Signed `.apk`)
Requires Android Studio (or Android SDK + JDK 17):
```bash
cd android
./gradlew assembleRelease
# Output APK: android/app/build/outputs/apk/release/app-release.apk
```
Install on your phone via USB:
```bash
adb install app/build/outputs/apk/release/app-release.apk
```

### 3. iOS (Xcode)
Open `ios/` in Xcode on macOS, add the **ReplayKit** Broadcast Upload Extension capability, and run on your iPhone/iPad.

### 4. MCP Server Connection
```bash
cd mcp-server
npm install
node server.js
```
