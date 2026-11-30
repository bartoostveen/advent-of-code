package nl.bartoostveen.aoc.util

import java.awt.Toolkit
import java.awt.datatransfer.StringSelection

private fun String.copyToClipboardXorg() {
    val selection = StringSelection(this)
    Toolkit.getDefaultToolkit().systemClipboard.setContents(selection, selection)
}

private fun String.copyToClipboardWayland() =
    ProcessBuilder("wl-copy").start().outputStream.bufferedWriter().use {
        it.write(this)
        it.flush()
    }

fun String.copyToClipboard() =
    if ("WAYLAND_DISPLAY" in System.getenv()) copyToClipboardWayland() else copyToClipboardXorg()
