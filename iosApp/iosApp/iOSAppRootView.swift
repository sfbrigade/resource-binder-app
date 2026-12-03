//
//  RootView.swift
//  iosApp
//
//  Created by Francis Li on 12/2/26.
//

import SwiftUI

struct iOSAppRootView: View {
    var body: some View {
        Group {
            if iOSAppState.shared.isInitialized {
                if iOSAppState.shared.isLoggedIn {
                    Text("Logged in")
                } else {
                    OnboardingFlowScreen()
                }
            } else {
                InterstitialScreen()
            }
        }
    }
}

#Preview {
    iOSAppRootView()
}
