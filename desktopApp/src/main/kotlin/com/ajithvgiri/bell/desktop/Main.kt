package com.ajithvgiri.bell.desktop

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.ajithvgiri.bell.compose.BellApp
import kotlinx.coroutines.flow.MutableSharedFlow
import java.awt.Toolkit

fun main() = application {
    val ringEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    Window(onCloseRequest = ::exitApplication, title = "Bell") {
        BellApp(
            ringEvents = ringEvents,
            onRing = {
                ringEvents.tryEmit(Unit)
                Toolkit.getDefaultToolkit().beep()
            },
        )
    }
}
