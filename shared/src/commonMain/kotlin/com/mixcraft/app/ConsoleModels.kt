package com.mixcraft.app

enum class AppDestination {
    CONNECT,
    CONSOLE,
    CHANNEL_DETAIL,
    ANALYZER,
    STUDIO,
    MORE
}

data class ConsoleChannel(
    val id: String,
    val name: String,
    val kind: String
)

/**
 * Layout-only sample metadata. It intentionally contains no fader, mute,
 * solo, pan, peak or meter values.
 */
object ConsolePreviewData {
    val channels = listOf(
        ConsoleChannel(id = "input-1", name = "KICK", kind = "INPUT"),
        ConsoleChannel(id = "input-2", name = "SNARE", kind = "INPUT"),
        ConsoleChannel(id = "input-3", name = "BASS", kind = "INPUT"),
        ConsoleChannel(id = "input-4", name = "GTR", kind = "INPUT")
    )

    const val selectedChannelId = "input-2"

    fun channelById(id: String): ConsoleChannel? =
        channels.firstOrNull { it.id == id }
}
