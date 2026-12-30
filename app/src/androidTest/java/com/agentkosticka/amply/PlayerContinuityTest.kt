package com.agentkosticka.amply

import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Process
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test

class PlayerContinuityTest {
    @Test fun reducingGainKeepsOurSilentTrackMoving() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("testShizuku") == "true")
        val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as AmplyApplication
        val service = app.runtime.shizukuVolumeManager
        runBlocking {
            withTimeout(15_000) {
                while (!service.isConnected) delay(100)
            }
            val silence = ShortArray(48_000 * 10)
            val track = AudioTrack.Builder()
                .setAudioFormat(AudioFormat.Builder().setSampleRate(48_000)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT).build())
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(silence.size * 2)
                .build()
            try {
                assertEquals(silence.size, track.write(silence, 0, silence.size))
                track.play()
                delay(500)
                val player = requireNotNull(service.getActivePlaybacks()).single {
                    it.uid == Process.myUid() && it.pid == Process.myPid() && it.state == 2
                }
                var position = track.playbackHeadPosition
                assertTrue(position > 0)
                for (step in 19 downTo 0) {
                    val level = step / 20f
                    assertTrue(service.setPlayerVolume(player.piid, level * level))
                    delay(100)
                    assertEquals(AudioTrack.PLAYSTATE_PLAYING, track.playState)
                    val next = track.playbackHeadPosition
                    assertTrue("Playback moved from $position to $next at step $step", next > position)
                    position = next
                }
            } finally {
                track.release()
            }
        }
    }
}
