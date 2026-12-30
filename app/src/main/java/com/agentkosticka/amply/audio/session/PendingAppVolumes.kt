package com.agentkosticka.amply.audio.session

import com.agentkosticka.amply.profiles.ProfileVolumeContext
import com.agentkosticka.amply.settings.model.AppIdentity
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Keep the latest accepted slider value through player refreshes until its save completes. */
internal class PendingAppVolumes(private val scope: CoroutineScope, private val delayMs: Long) {
    private data class Edit(val volume: Float, val origin: ProfileVolumeContext, val job: Job)
    private val edits = ConcurrentHashMap<AppIdentity, Edit>()

    fun volume(identity: AppIdentity, origin: ProfileVolumeContext): Float? =
        edits[identity]?.takeIf { it.origin == origin }?.volume

    fun schedule(identity: AppIdentity, volume: Float, origin: ProfileVolumeContext, save: suspend () -> Unit) {
        val job = scope.launch(start = CoroutineStart.LAZY) {
            delay(delayMs)
            save()
        }
        val edit = Edit(volume, origin, job)
        edits.put(identity, edit)?.job?.cancel()
        job.invokeOnCompletion { edits.remove(identity, edit) }
        job.start()
    }

    fun clear() {
        edits.values.forEach { it.job.cancel() }
        edits.clear()
    }
}
