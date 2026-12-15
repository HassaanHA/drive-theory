import SwiftUI
import WidgetKit
import ComposeApp

@main
struct iOSApp: App {

    init() {
        KoinExtensionsKt.doInitKoin()
        // Writes the widget's texts to the shared App Group whenever they change, then asks WidgetKit to redraw.
        WidgetBridgeKt.startWidgetUpdates {
            WidgetCenter.shared.reloadAllTimelines()
        }
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
