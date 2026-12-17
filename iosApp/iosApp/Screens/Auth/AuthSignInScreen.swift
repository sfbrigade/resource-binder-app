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
            Image("Placeholder")
                .resizable()
                .scaledToFit()
                .containerRelativeFrame(.horizontal) { width, _ in
                    width * 0.33 // 80% of the container's width
                }
                .padding(.top, 100)
                .padding()
            Group {
                switch state {
                case .start, .sending:
                    Text("Sign in with your work email")
                        .font(.title)
                        .padding(.bottom, 4)
                    Text("We’ll send you a secure sign-in link.")
                        .foregroundStyle(.gray)
                        .multilineTextAlignment(.center)
                        .lineSpacing(6)
                    CustomTextField("name@organization.org",
                                    text: $email)
                        .keyboardType(.emailAddress)
                        .textInputAutocapitalization(.never)
                        .autocorrectionDisabled()
                        .disabled(state == .sending)
                        .padding(.vertical)
                    Button(action: { sendLink(.sending) }, label: {
                        if state == .sending {
                            HStack {
                                ProgressView()
                                    .progressViewStyle(.circular)
                                    .controlSize(.regular)
                                Text("Sending sign-in link...")
                            }
                            .frame(maxWidth: .infinity)
                        } else {
                            Text("Send sign-in link")
                                .frame(maxWidth: .infinity)
                        }
                    })
                    .buttonStyle(.primary)
                    .disabled(email == "" || state == .sending)
                    Spacer()
                case .waiting, .resending:
                    Text("Check your email")
                        .font(.title)
                        .padding(.bottom, 4)
                    Text("We’ve sent a secure sign-in link to \(email). Open it on this device to continue.")
                        .foregroundStyle(.gray)
                        .multilineTextAlignment(.center)
                        .lineSpacing(6)
                    Spacer()
                    Button("Change email") {
                        state = .start
                    }
                    .tint(.black)
                    .padding()
                    if state == .resending {
                        Button(action: {}, label: {
                            HStack {
                                ProgressView()
                                    .progressViewStyle(.circular)
                                    .controlSize(.regular)
                                Text("Resending sign-in link...")
                            }
                            .frame(maxWidth: .infinity)
                        })
                        .buttonStyle(.primary)
                        .disabled(true)
                    } else if seconds > 0 {
                        Button {} label: {
                            Text("Resend link in \(seconds)s")
                                .frame(maxWidth: .infinity)
                        }
                        .buttonStyle(.primary)
                        .disabled(true)
                    } else {
                        Button {
                            sendLink(.resending)
                        } label: {
                            Text("Resend link")
                                .frame(maxWidth: .infinity)
                        }
                        .buttonStyle(.primary)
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
                .hideSharedBackground()
            }
        }
    }
}

#Preview {
    AuthSignInScreen()
}
