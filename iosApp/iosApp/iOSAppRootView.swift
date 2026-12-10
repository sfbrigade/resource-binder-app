//
//  RootView.swift
//  iosApp
//
//  Created by Francis Li on 12/2/26.
//

import SwiftUI

struct iOSAppRootView: View {
    @State private var isShowingAuthModal = false
    var body: some View {
        Group {
            if iOSAppState.shared.isInitialized {
                if iOSAppState.shared.isLoggedIn {
                    Text("Logged in")
                } else {
                    OnboardingFlowScreen(isShowingAuthModal: $isShowingAuthModal)
                }
            } else {
                InterstitialScreen()
            }
        }
        .fullScreenCover(isPresented: $isShowingAuthModal) {
            AuthModalScreen()
        }
    }
}

#Preview {
    iOSAppRootView()
}
