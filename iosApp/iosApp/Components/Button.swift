//
//  Button.swift
//  iosApp
//
//  Created by Francis Li on 12/16/26.
//

import SwiftUI

struct PrimaryButtonStyle: PrimitiveButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        Button(configuration)
            .buttonStyle(.borderedProminent)
            .controlSize(.extraLarge)
            .tint(.black)
    }
}

extension PrimitiveButtonStyle where Self == PrimaryButtonStyle {
    static var primary: PrimaryButtonStyle {
        PrimaryButtonStyle()
    }
}

struct SecondaryButtonStyle: PrimitiveButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        Button(configuration)
            .buttonStyle(.bordered)
            .tint(.clear)
            .foregroundStyle(.gray)
            .controlSize(.extraLarge)
            .background(
                Capsule()
                    .stroke(.gray, lineWidth: 1.5)
            )
    }
}

extension PrimitiveButtonStyle where Self == SecondaryButtonStyle {
    static var secondary: SecondaryButtonStyle {
        SecondaryButtonStyle()
    }
}

#Preview {
    VStack {
        Button("Primary") {

        }.buttonStyle(.primary)
        Button("Secondary") {

        }.buttonStyle(.secondary)
    }
}
