package com.agentkosticka.amply.audio.session

import com.agentkosticka.amply.profiles.ProfileVolumeContext
import com.agentkosticka.amply.settings.model.AppIdentity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PendingAppVolumesTest {
    private val app = AppIdentity(0, "com.example.music")
    private val origin = ProfileVolumeContext("speaker", 1, 1)

    @Test fun refreshDuringDragAndSaveUsesOnlyTheLatestEditForThisOutput() = runTest {
        val pending = PendingAppVolumes(this, 300)
        val saved = mutableListOf<Float>()
        pending.schedule(app, 0.7f, origin) { saved.add(0.7f) }
        advanceTimeBy(200)
        pending.schedule(app, 0.2f, origin) { delay(50); saved.add(0.2f) }
        advanceTimeBy(310)
        assertTrue(saved.isEmpty())
        assertEquals(0.2f, pending.volume(app, origin))
        assertNull(pending.volume(app, origin.copy(outputGeneration = 2)))
        assertNull(pending.volume(app.copy(userId = 10), origin))
        assertNull(pending.volume(app.copy(packageName = "com.other"), origin))
        advanceTimeBy(50)
        assertEquals(listOf(0.2f), saved)
        assertNull(pending.volume(app, origin))
    }

    @Test fun stoppingCancelsAllPendingWrites() = runTest {
        val pending = PendingAppVolumes(this, 300)
        pending.schedule(app, 0f, origin) { fail("Unexpected write") }
        pending.clear()
        advanceTimeBy(500)
        assertNull(pending.volume(app, origin))
    }
}
