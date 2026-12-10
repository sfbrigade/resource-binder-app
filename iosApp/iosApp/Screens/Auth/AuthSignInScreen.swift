//
//  AuthSignInScreen.swift
//  iosApp
//
//  Created by Francis Li on 12/9/26.
//

import SwiftUI

private enum AuthSignInState: Comparable {
    case start, sending, waiting, resending
}

private let resendInterval = 3

struct AuthSignInScreen: View {
    var dismiss: DismissAction?
    @State private var email: String = ""
    @State private var state: AuthSignInState = .start
    @State private var seconds: Int = resendInterval

    private func sendLink(_ newState: AuthSignInState) {
        state = newState
        Task {
            try? await Task.sleep(for: .seconds(2))
            state = .waiting
            seconds = resendInterval
            let startedAt = Date.now
            while seconds > 0 {
                try? await Task.sleep(for: .seconds(1))
                seconds = resendInterval - Int(Date.now.timeIntervalSince(startedAt))
            }
        }
    }

    var body: some View {
        VStack {
            Group {
                switch state {
                case .start, .sending:
                    Text("Sign in with your work email")
                    Text("We’ll send you a secure sign-in link.")
                    TextField("name@organization.org", text: $email)
                        .textFieldStyle(.roundedBorder)
                        .disabled(state == .sending)
                    Button(action: { sendLink(.sending) }, label: {
                        if state == .sending {
                            HStack {
                                ProgressView()
                                    .progressViewStyle(.circular)
                                    .controlSize(.regular)
                                Text("Sending sign-in link...")
                            }
                        } else {
                            Text("Send sign-in link")
                        }
                    })
                    .buttonStyle(.borderedProminent)
                    .controlSize(.extraLarge)
                    .disabled(email == "" || state == .sending)
                case .waiting, .resending:
                    Text("Check your email")
                    Text("We’ve sent a secure sign-in link to \(email). Open it on this device to continue.")
                    Button("Change email") {
                        state = .start
                    }
                    if state == .resending {
                        Button(action: {}, label: {
                            HStack {
                                ProgressView()
                                    .progressViewStyle(.circular)
                                    .controlSize(.regular)
                                Text("Resending sign-in link...")
                            }
                        })
                        .buttonStyle(.borderedProminent)
                        .controlSize(.extraLarge)
                        .disabled(true)
                    } else if seconds > 0 {
                        Button("Resend link in \(seconds)s") {}
                            .buttonStyle(.borderedProminent)
                            .controlSize(.extraLarge)
                            .disabled(true)
                    } else {
                        Button("Resend link", action: { sendLink(.resending) })
                            .buttonStyle(.borderedProminent)
                            .controlSize(.extraLarge)
                    }
                }
            }
        }
        .padding(.all)
        .toolbar {
            if state > .sending {
                ToolbarItem(placement: .topBarTrailing) {
                    Button("(dev sign in)") {
                        iOSAppState.shared.isLoggedIn = true
                        dismiss?()
                    }
                }
            }
        }
    }
}

#Preview {
    AuthSignInScreen()
}
