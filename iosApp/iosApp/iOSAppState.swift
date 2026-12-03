//
//  iOSAppState.swift
//  iosApp
//
//  Created by Francis Li on 12/2/26.
//

import Foundation
import Network

@MainActor
@Observable
class iOSAppState {
    static let shared = iOSAppState()

    var isOnline: Bool?
    var isInitialized = false
    var isLoggedIn: Bool = false

    private init() {
        Task {
            do {
                // check keychain for auth credentials
                // if present, hit server to verify if still valid
                try await Task.sleep(for: .seconds(2))
                iOSAppState.shared.isInitialized = true
            } catch {
                // reset to a not-logged-in state
            }
        }
    }

    func monitorNetwork() async {
        for await path in NWPathMonitor() {
            switch path.status {
            case .satisfied:
                iOSAppState.shared.isOnline = true
            case .unsatisfied:
                iOSAppState.shared.isOnline = false
            default:
                iOSAppState.shared.isOnline = nil
            }
        }
    }
}
