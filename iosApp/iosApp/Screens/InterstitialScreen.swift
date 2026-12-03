//
//  InterstitialScreen.swift
//  iosApp
//
//  Created by Francis Li on 12/2/26.
//

import SwiftUI

struct InterstitialScreen: View {
    var body: some View {
        ProgressView()
            .progressViewStyle(.circular)
            .controlSize(.extraLarge)
    }
}

#Preview {
    InterstitialScreen()
}
