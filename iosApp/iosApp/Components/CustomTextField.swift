//
//  CustomTextField.swift
//  iosApp
//
//  Created by Francis Li on 12/16/26.
//

import SwiftUI

struct CustomTextField: View {
    let placeholder: String
    @Binding var text: String

    @FocusState private var isFocused: Bool
    @Environment(\.isEnabled) private var isEnabled

    init(_ placeholder: String, text: Binding<String>) {
        self.placeholder = placeholder
        self._text = text
    }

    var body: some View {
        TextField(placeholder, text: $text)
            .focused($isFocused)
            .padding()
            .overlay(
                Capsule()
                    .stroke(isFocused ? .blue : .gray, lineWidth: 1)
            )
            .disabled(!isEnabled)
    }
}

#Preview {
    @Previewable @State var text = ""
    CustomTextField("Placeholder", text: $text)
        .padding()
}
