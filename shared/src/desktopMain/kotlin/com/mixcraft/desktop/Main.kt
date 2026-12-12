package com.mixcraft.desktop

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.mixcraft.app.MixCraftApp
import com.mixcraft.app.theme.MixCraftTheme

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "MixCraft"
    ) {
        MixCraftTheme {
            MixCraftApp()
        }
    }
}
