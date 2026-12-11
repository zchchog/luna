package tv.luna.player

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class IptvApp : Application(), coil.ImageLoaderFactory {
    lateinit var container: AppContainer
        private set

    /** Pictures (logos, covers) kept in memory: a modest share, smaller still on a small box. */
    override fun newImageLoader(): coil.ImageLoader = coil.ImageLoader.Builder(this)
        .memoryCache { coil.memory.MemoryCache.Builder(this).maxSizePercent(if (tv.luna.player.util.isLightDevice(this)) 0.05 else 0.1).build() }
        .crossfade(false)
        .build()

    /** Out of sight or short of memory: let go of the pictures held for the screen. */
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= TRIM_MEMORY_UI_HIDDEN) coil.Coil.imageLoader(this).memoryCache?.clear()
    }

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        tv.luna.player.recording.RecordingTip.prefs = getSharedPreferences("luna_tips", MODE_PRIVATE)
        // Once per old playlist: encrypt its login and take it out of saved links (no-op afterwards).
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            container.search // created here, not lazily on the main thread (it registers a Room observer)
            runCatching { container.providerRepository.sealOldRows() }.onFailure { android.util.Log.e("IptvApp", "Sealing logins failed", it) }
            // A fresh process runs no recording: alarms are set again (boot and updates clear them) and cut-off rows closed.
            runCatching { container.recordingScheduler.rearm { container.recordings.running.value.keys } }
                .onFailure { android.util.Log.e("IptvApp", "Setting recording alarms failed", it) }
            runCatching { container.recordings.applySeries() }.onFailure { android.util.Log.e("IptvApp", "Series rules failed", it) }
            runCatching { container.reminders.rearm() }.onFailure { android.util.Log.e("IptvApp", "Setting reminder alarms failed", it) }
        }
    }
}
