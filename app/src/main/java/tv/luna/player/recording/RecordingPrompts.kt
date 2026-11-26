package tv.luna.player.recording

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import kotlinx.coroutines.delay
import tv.luna.player.ui.MenuFrame
import tv.luna.player.ui.MenuItem

/** Questions and notices about connections and recordings, shown by the activity's prompt host. */
sealed interface Prompt {
    /** Decision 8: a scheduled recording needs the connection the player holds. No answer by [deadline] = record. */
    data class StartsSoon(val id: Long, val title: String, val channel: String, val deadline: Long) : Prompt
    /** Decision 9: watching needs the connection a recording holds. */
    data class StopRecordingToWatch(val title: String, val onStop: () -> Unit) : Prompt
    /** Decision 10: Record now needs the connection the player holds. */
    data class RecordNowStopsWatching(val channel: String, val onRecord: () -> Unit) : Prompt
    /** [leavePlayer]: playback was stopped for a recording; a full-screen live player returns to the guide. */
    data class Notice(val text: String, val leavePlayer: Boolean = false) : Prompt
    /** A recording was set, with a short note on how recording works (until "Don't show again"). */
    data class RecordingTip(val text: String) : Prompt
    /** A TV guide reminder going off while Luna is open. */
    data class Reminder(val title: String, val channel: String, val channelId: Long) : Prompt
}

/** Shows the repository's current [Prompt]; drawn last over every screen. [onLeavePlayer] returns a live player to the guide. */
@androidx.compose.runtime.Composable
fun PromptHost(repo: RecordingRepository, onWatch: (Long) -> Unit = {}, onLeavePlayer: () -> Unit) {
    val p by repo.prompt.collectAsState()
    fun clear(q: Prompt) { if (repo.prompt.value == q) repo.prompt.value = null }
    when (val q = p) {
        null -> Unit
        is Prompt.StartsSoon -> {
            // No answer = record: the prompt just goes away at the start.
            LaunchedEffect(q) { delay((q.deadline - System.currentTimeMillis()).coerceAtLeast(0)); clear(q) }
            MenuFrame("Recording starts soon", onDismiss = { clear(q) }) { first ->
                Body("Recording ${q.title} on ${q.channel} starts in 1 minute. Your login allows one stream, so watching will stop.")
                MenuItem("Record", Modifier.focusRequester(first)) { clear(q) }
                MenuItem("Keep watching", Modifier) { repo.keepWatching(q.id) }
            }
        }
        is Prompt.StopRecordingToWatch -> MenuFrame("Stop recording?", onDismiss = { repo.keepRecording() }) { first ->
            Body("Watching needs your only connection, so recording ${q.title} will stop. Stop recording?")
            MenuItem("Keep recording", Modifier.focusRequester(first)) { repo.keepRecording() }
            MenuItem("Stop recording", Modifier) { clear(q); q.onStop() }
        }
        is Prompt.RecordNowStopsWatching -> MenuFrame("Record ${q.channel}?", onDismiss = { clear(q) }) { first ->
            Body("Recording needs your only connection, so watching will stop.")
            MenuItem("Record", Modifier.focusRequester(first)) { clear(q); q.onRecord(); onLeavePlayer() }
            MenuItem("Cancel", Modifier) { clear(q) }
        }
        is Prompt.Reminder -> MenuFrame("Starting now", onDismiss = { clear(q) }) { first ->
            Body("${q.title} is starting on ${q.channel}.")
            MenuItem("Watch now", Modifier.focusRequester(first)) { clear(q); onWatch(q.channelId) }
            MenuItem("Dismiss", Modifier) { clear(q) }
        }
        is Prompt.RecordingTip -> MenuFrame(q.text, onDismiss = { clear(q) }) { first ->
            Body("Luna records in the background, so you can press Home, use other apps or turn the TV screen off. " +
                "Just keep the box plugged in and online until it finishes.")
            MenuItem("OK", Modifier.focusRequester(first)) { clear(q) }
            MenuItem("Don't show this again", Modifier) { RecordingTip.hide(); clear(q) }
        }
        is Prompt.Notice -> {
            LaunchedEffect(q) { if (q.leavePlayer) onLeavePlayer(); delay(4_000); clear(q) }
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                Text(q.text, fontSize = 14.sp, color = Color.White, modifier = Modifier.padding(bottom = 40.dp)
                    .background(tv.luna.player.ui.PanelBrush, RoundedCornerShape(20.dp)).padding(horizontal = 20.dp, vertical = 9.dp))
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun Body(text: String) = Text(text, fontSize = 15.sp, color = Color.White, modifier = Modifier.padding(bottom = 10.dp))
