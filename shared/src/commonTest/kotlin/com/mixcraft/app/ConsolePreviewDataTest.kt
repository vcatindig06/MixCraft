package com.mixcraft.app

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class ConsolePreviewDataTest {
    @Test
    fun previewContainsOnlyChannelIdentityMetadata() {
        assertEquals(4, ConsolePreviewData.channels.size)
        assertEquals(listOf("KICK", "SNARE", "BASS", "GTR"), ConsolePreviewData.channels.map { it.name })
        assertEquals(4, ConsolePreviewData.channels.map { it.id }.distinct().size)
    }

    @Test
    fun defaultSelectedChannelExistsAndUnknownIdsDoNotResolve() {
        assertNotNull(ConsolePreviewData.channelById(ConsolePreviewData.selectedChannelId))
        assertNull(ConsolePreviewData.channelById("not-a-channel"))
    }
}
