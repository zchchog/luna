package tv.luna.player.data.security

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

/** The web address of Luna's sign-in helper (the Google Sheet script). It is an address, not a secret. Empty = not set up yet. */
object SignInConfig {
    const val URL = "https://script.google.com/macros/s/AKfycbxLMPkRb2R3p_6tcI1cF8qy3rL7ezW01vcq3mBbF0OS3nVy-9rbTVkfcRVRa3Feg0YF/exec"
}

/**
 * Sign in by email: the person types their email, gets a 6-digit code by email, types it, and stays signed in. Whether an
 * email may sign in is decided online (the list lives in a Google Sheet). While offline a sign-in keeps working for
 * [GRACE_DAYS] days since it was last confirmed; it is checked again each time Luna opens online.
 */
class SignIn(private val prefs: DataStore<Preferences>, private val http: OkHttpClient, private val url: String) {
    enum class Result { OK, WRONG, EXPIRED, LOCKED, NETWORK }
    enum class Check { STILL_OK, REJECTED, UNREACHABLE }

    private val token = stringPreferencesKey("signin_token")
    private val email = stringPreferencesKey("signin_email")
    private val confirmedAt = longPreferencesKey("signin_confirmed")

    val enabled: Boolean get() = url.isNotBlank()

    suspend fun signedInEmail(): String? = prefs.data.first()[email]

    /** Signed in, and confirmed recently enough to trust without asking the helper. */
    suspend fun isSignedIn(): Boolean {
        val p = prefs.data.first()
        if (p[token].isNullOrEmpty()) return false
        return System.currentTimeMillis() - (p[confirmedAt] ?: 0L) < GRACE_DAYS * DAY
    }

    /** Asks for a code to be emailed. True when the helper answered (it says the same whether or not the email is on the list). */
    suspend fun requestCode(address: String, device: String): Boolean =
        post(JSONObject().put("action", "request").put("email", address.trim()).put("device", device))?.optBoolean("ok") == true

    suspend fun verify(address: String, code: String, device: String): Result {
        val r = post(JSONObject().put("action", "verify").put("email", address.trim()).put("code", code.trim()).put("device", device))
            ?: return Result.NETWORK
        if (r.optBoolean("ok")) {
            prefs.edit { it[token] = r.getString("token"); it[email] = address.trim().lowercase(); it[confirmedAt] = System.currentTimeMillis() }
            return Result.OK
        }
        return when (r.optString("error")) { "wrong" -> Result.WRONG; "locked" -> Result.LOCKED; else -> Result.EXPIRED }
    }

    /** Asks whether this sign-in is still wanted. A rejection signs out; no answer changes nothing. */
    suspend fun recheck(): Check {
        val t = prefs.data.first()[token] ?: return Check.REJECTED
        val r = post(JSONObject().put("action", "check").put("token", t)) ?: return Check.UNREACHABLE
        if (r.optBoolean("ok")) { prefs.edit { it[confirmedAt] = System.currentTimeMillis() }; return Check.STILL_OK }
        if (r.optString("error") == "server") return Check.UNREACHABLE
        signOut()
        return Check.REJECTED
    }

    suspend fun signOut() { prefs.edit { it.remove(token); it.remove(email); it.remove(confirmedAt) } }

    private suspend fun post(body: JSONObject): JSONObject? = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder().url(url).post(body.toString().toRequestBody("application/json".toMediaType())).build()
            http.newCall(req).execute().use { r -> if (r.isSuccessful) JSONObject(r.body?.string().orEmpty()) else null }
        }.getOrNull()
    }

    companion object {
        const val GRACE_DAYS = 30L
        private const val DAY = 24 * 3_600_000L
    }
}
