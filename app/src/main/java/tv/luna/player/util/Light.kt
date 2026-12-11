package tv.luna.player.util

import android.app.ActivityManager
import android.content.Context
import android.os.Process
import kotlinx.coroutines.asCoroutineDispatcher
import java.util.concurrent.Executors

/** A small-memory box (a Fire TV Stick and the like): the app then keeps less in memory and skips decorations. */
fun isLightDevice(context: Context): Boolean {
    val am = context.getSystemService(ActivityManager::class.java)
    return am.isLowRamDevice || am.memoryClass <= 192
}

/**
 * One thread that runs at background priority, for heavy work nobody is waiting on (reading a big TV guide), so
 * the video and the screen keep the processor to themselves while it runs.
 */
object BackgroundWork {
    val dispatcher = Executors.newSingleThreadExecutor { r ->
        Thread({ Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND); r.run() }, "luna-background")
    }.asCoroutineDispatcher()
}
