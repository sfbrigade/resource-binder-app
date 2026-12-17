//
//  AuthFlowScreen.swift
//  iosApp
//
//  Created by Francis Li on 12/9/26.
//

import SwiftUI

struct AuthModalScreen: View {
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        NavigationStack {
            VStack {
                Text("Text")
                NavigationLink("Sign in") {
                    AuthSignInScreen(dismiss: dismiss)
                }
                .buttonStyle(.borderedProminent)
                .controlSize(.extraLarge)
                Button("Need access? Request access") {

                }
                .buttonStyle(.borderedProminent)
                .controlSize(.extraLarge)
            }
            .toolbar {
                ToolbarItem(placement: .topBarLeading) {
                    Button("Close") {
                        dismiss()
                    }
                }
                .hideSharedBackground()
            }
        }
    }
}

#Preview {
    AuthModalScreen()
}
