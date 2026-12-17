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
                Image("Placeholder")
                    .resizable()
                    .scaledToFit()
                    .containerRelativeFrame(.horizontal) { width, _ in
                        width * 0.33 // 80% of the container's width
                    }
                Text("Text")
                    .font(.title)
                    .padding()
                NavigationLink {
                    AuthSignInScreen(dismiss: dismiss)
                } label: {
                    Text("Sign in")
                        .frame(maxWidth: .infinity)
                }
                .buttonStyle(.primary)
                Button {

                } label: {
                    Text("Need access? Request access")
                        .frame(maxWidth: .infinity)
                }
                .buttonStyle(.secondary)
            }
            .padding()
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
