package com.earthonline.desktop

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.earthonline.app.EarthOnlineApp

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "地球online") {
        EarthOnlineApp()
    }
}

