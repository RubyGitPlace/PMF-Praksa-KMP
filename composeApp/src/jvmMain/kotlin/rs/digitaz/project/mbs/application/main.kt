package rs.digitaz.project.mbs.application

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import rs.digitaz.project.mbs.application.app.App

fun main() {

    System.setProperty("jdk.gtk.version", "3")
    System.setProperty("java.awt.headless", "false")

    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "My Book Recaps",
        ) {
            App()
        }
    }
}