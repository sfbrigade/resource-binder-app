//
//  ToolbarContent.swift
//  iosApp
//
//  Created by Francis Li on 12/16/26.
//

import SwiftUI

extension ToolbarContent {
    @ToolbarContentBuilder
    func hideSharedBackground() -> some ToolbarContent {
        if #available(iOS 26.0, *) {
            self.sharedBackgroundVisibility(.hidden)
        } else {
            self
        }
    }
}
