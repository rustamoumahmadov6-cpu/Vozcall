package tj.rustam.vozcall.auth

import android.content.Context
import android.content.SharedPreferences

class SessionStore(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveSession(session: AuthSession) {
        prefs.edit()
            .putString(KEY_PHONE, session.phoneNumber)
            .putString(KEY_TOKEN, session.sessionToken)
            .putLong(KEY_EXPIRES_AT, session.expiresAtEpochSec)
            .apply()
    }

    fun loadSession(): AuthSession? {
        val phone = prefs.getString(KEY_PHONE, null) ?: return null
        val token = prefs.getString(KEY_TOKEN, null) ?: return null
        val expiresAt = prefs.getLong(KEY_EXPIRES_AT, 0L)
        if (expiresAt <= nowEpochSec()) return null
        return AuthSession(
            phoneNumber = phone,
            sessionToken = token,
            expiresAtEpochSec = expiresAt
        )
    }

    fun isLoggedIn(): Boolean = loadSession() != null

    fun clearSession() {
        prefs.edit().clear().apply()
    }

    private fun nowEpochSec(): Long = System.currentTimeMillis() / 1000L

    companion object {
        private const val PREFS_NAME = "vozcall_session_prefs"
        private const val KEY_PHONE = "phone_number"
        private const val KEY_TOKEN = "session_token"
        private const val KEY_EXPIRES_AT = "expires_at_epoch_sec"
    }
}
