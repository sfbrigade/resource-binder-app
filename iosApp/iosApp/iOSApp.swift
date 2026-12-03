import SwiftUI

@main
struct iOSApp: App {
    var body: some Scene {
        WindowGroup {
//            ContentView()
            iOSAppRootView()
                .task {
                    await iOSAppState.shared.monitorNetwork()
                }
        }
    }
}
