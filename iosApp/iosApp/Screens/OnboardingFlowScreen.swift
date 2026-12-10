//
//  OnboardingFlowScreen.swift
//  iosApp
//
//  Created by Francis Li on 12/2/26.
//

import SwiftUI

private struct OnboardingFlowTabView: View {
    var body: some View {
        Text("Foo")
    }
}

struct OnboardingFlowScreen: View {
    @State private var selectedTab = 0
    @State private var isShowingAuthModal = false
    var body: some View {
        NavigationStack {
            VStack {
                TabView(selection: $selectedTab) {
                    OnboardingFlowTabView()
                        .tag(0)
                    OnboardingFlowTabView()
                        .tag(1)
                    OnboardingFlowTabView()
                        .tag(2)
                    OnboardingFlowTabView()
                        .tag(3)
                }
                .tabViewStyle(.page)
                .indexViewStyle(.page(backgroundDisplayMode: .always))
                Button(selectedTab < 3 ? "Next" : "Get Started") {
                    if selectedTab < 3 {
                        withAnimation(.easeInOut) {
                            selectedTab += 1
                        }
                    } else {
                        isShowingAuthModal = true
                    }
                }
                .buttonStyle(.borderedProminent)
                .controlSize(.extraLarge)
                .fullScreenCover(isPresented: $isShowingAuthModal) {
                    AuthModalScreen()
                }
            }
            .toolbar {
                if selectedTab > 0 {
                    ToolbarItem(placement: .topBarLeading) {
                        Button {
                            withAnimation(.easeInOut) {
                                selectedTab -= 1
                            }
                        } label: {
                            Image(systemName: "chevron.left")
                        }
                    }
                }
                ToolbarItem(placement: .topBarTrailing) {
                    Button("Skip") {
                        withAnimation(.easeInOut) {
                            selectedTab = 3
                        }
                    }
                    .disabled(selectedTab == 3)
                }
            }
        }
    }
}

#Preview {
    OnboardingFlowScreen()
}

