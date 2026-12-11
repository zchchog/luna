package tv.luna.player.ui.settings

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import tv.luna.player.IptvApp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.produceState
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import tv.luna.player.BuildConfig

/**
 * Settings > About. Plain lines, not boxes: only the update button can be pressed.
 * This is Luna's own version of the free, open source "IMD TV" player by majorleeevil; the GPL-3.0 licence requires keeping
 * that credit and the licence, so the last line says so.
 */
@Composable
fun AboutRows(s: tv.luna.player.data.settings.AppSettings, first: Modifier, onCheckOnOpen: (Boolean) -> Unit) {
    var result by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    Text("Created by Luna Developers", fontSize = 18.sp, color = Color.White, modifier = Modifier.padding(start = 4.dp, bottom = 6.dp))
    Text("Version ${BuildConfig.VERSION_NAME}", fontSize = 16.sp, color = Color.White, modifier = Modifier.padding(start = 4.dp, bottom = 6.dp))
    Text("Based on IMD TV. Licence: GPL-3.0", fontSize = 16.sp, color = Color.White, modifier = Modifier.padding(start = 4.dp, bottom = 6.dp))
    Text("Show covers from tvmaze.com", fontSize = 13.sp, color = Color.White.copy(alpha = .7f), modifier = Modifier.padding(start = 4.dp, bottom = 18.dp))
    // Checks github.com/zchchog/lunaro-tv; OK opens the update prompt when a newer version is out.
    val updater = (LocalContext.current.applicationContext as IptvApp).container.updater
    val update by updater.available.collectAsState()
    var checking by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val u = update
    SettingRow("Check for updates", result ?: if (u != null) "Version ${u.version} is available. Press OK to update" else "Look for a newer version of Luna",
        null, first, busy = checking) {
        if (u != null) updater.prompt.value = true
        else if (!checking) scope.launch {
            checking = true
            val ok = updater.check(manual = true)
            checking = false
            result = if (!ok) "Couldn't check for updates. Check your connection" else if (updater.available.value == null) "You have the latest version" else null
        }
    }
    SwitchRow("Check for updates when Luna opens", "Show a pop-up whenever a new version is out", s.checkUpdatesOnOpen) { onCheckOnOpen(it) }
    // Signed in by email: shows who, and lets them sign out (for example before handing the box on).
    val signIn = (LocalContext.current.applicationContext as IptvApp).container.signIn
    val who by produceState<String?>(null) { value = signIn.signedInEmail() }
    var confirmOut by remember { mutableStateOf(false) }
    if (signIn.enabled && who != null) SettingRow("Signed in as $who", "Sign out of Luna on this box", null) { confirmOut = true }
    if (confirmOut) tv.luna.player.ui.ContextMenu("Sign out of Luna?", listOf(
        "Sign out" to { confirmOut = false; androidx.lifecycle.ViewModelProvider(context as androidx.activity.ComponentActivity)[tv.luna.player.ui.AppViewModel::class.java].signOut() },
        "Cancel" to { confirmOut = false },
    )) { confirmOut = false }
}
