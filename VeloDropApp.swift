import SwiftUI
import ReplayKit
import AVFoundation

@main
struct VeloDropApp: App {
    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}

struct ContentView: View {
    @State private var isStreaming = false
    private let recorder = RPScreenRecorder.shared()

    var body: some View {
        VStack(spacing: 20) {
            Text("VeloDrop Live")
                .font(.largeTitle.bold())
            Button(isStreaming ? "Stop Live Screen" : "Start Live Screen Stream") {
                toggleLiveCapture()
            }
            .buttonStyle(.borderedProminent)
        }
        .padding()
        .preferredColorScheme(.dark)
    }

    func toggleLiveCapture() {
        if isStreaming {
            recorder.stopCapture { _ in isStreaming = false }
        } else {
            recorder.isMicrophoneEnabled = true
            recorder.startCapture(handler: { sampleBuffer, bufferType, error in
                // Stream continuous CMSampleBuffer video & audio frames over WebSocket
            }) { error in
                if error == nil { isStreaming = true }
            }
        }
    }
}
