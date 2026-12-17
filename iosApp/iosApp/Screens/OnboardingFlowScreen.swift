//
//  OnboardingFlowScreen.swift
//  iosApp
//
//  Created by Francis Li on 12/2/26.
//

import SwiftUI

private let tabs = [
    (image: "Placeholder", text: "Short title and some description"),
    (image: "Placeholder", text: "Short title and some description"),
    (image: "Placeholder", text: "Short title and some description"),
    (image: "Placeholder", text: "Short title and some description"),
]

private struct OnboardingFlowTabView: View {
    var index: Int
    var body: some View {
        VStack {
            Image(tabs[index].image)
                .padding()
            Text(tabs[index].text)
                .font(.title)
                .padding()
                .multilineTextAlignment(.center)
        }
    }
}

struct OnboardingFlowScreen: View {
    @Binding var isShowingAuthModal: Bool
    @State private var selectedTab = 0
    var body: some View {
        NavigationStack {
            VStack {
                TabView(selection: $selectedTab) {
                    OnboardingFlowTabView(index: 0)
                        .tag(0)
                    OnboardingFlowTabView(index: 1)
                        .tag(1)
                    OnboardingFlowTabView(index: 2)
                        .tag(2)
                    OnboardingFlowTabView(index: 3)
                        .tag(3)
                }
                .tabViewStyle(.page)
                .indexViewStyle(.page(backgroundDisplayMode: .always))
                Button(selectedTab < tabs.count - 1 ? "Next" : "Get Started") {
                    if selectedTab < tabs.count - 1 {
                        withAnimation(.easeInOut) {
                            selectedTab += 1
                        }
                    } else {
                        isShowingAuthModal = true
                    }
                }
                .buttonStyle(.primary)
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
                            selectedTab = tabs.count - 1
                        }
                    }
                    .disabled(selectedTab == tabs.count - 1)
                }
                .hideSharedBackground()
            }
        }
    }
}

#Preview {
    @Previewable @State var isShowingAuthModal = false
    OnboardingFlowScreen(isShowingAuthModal: $isShowingAuthModal)
}

