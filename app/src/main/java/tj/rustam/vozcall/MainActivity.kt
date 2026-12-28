package tj.rustam.vozcall

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import tj.rustam.vozcall.auth.PhoneAuthService
import tj.rustam.vozcall.auth.SessionStore
import tj.rustam.vozcall.core.AppConfig

class MainActivity : AppCompatActivity() {

    private lateinit var sessionStore: SessionStore
    private val phoneAuthService = PhoneAuthService()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sessionStore = SessionStore(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 96, 48, 48)
        }

        val title = TextView(this).apply {
            text = "${AppConfig.APP_NAME} — Мушоирати онлайн"
            textSize = 22f
        }

        val statusText = TextView(this).apply {
            textSize = 15f
            setPadding(0, 24, 0, 24)
        }

        val phoneInput = EditText(this).apply {
            hint = "Рақами телефон (+992901234567)"
            setText(AppConfig.DEFAULT_COUNTRY_CODE)
        }

        val sendOtpBtn = Button(this).apply {
            text = "Фиристодани рамзи OTP"
        }

        val logoutBtn = Button(this).apply {
            text = "Баромадан аз аккаунт"
        }

        fun refreshUi() {
            val activeSession = sessionStore.loadSession()
            if (activeSession != null) {
                statusText.text = "Воридшуда: ${activeSession.phoneNumber}"
                logoutBtn.isEnabled = true
            } else {
                statusText.text = "Барои оғоз рақами телефонро ворид кунед."
                logoutBtn.isEnabled = false
            }
        }

        sendOtpBtn.setOnClickListener {
            val result = phoneAuthService.requestOtp(phoneInput.text.toString())
            statusText.text = result.fold(
                onSuccess = { normalized -> "Рамз ба $normalized фиристода шуд (омода ба тасдиқ)." },
                onFailure = { err -> "Хатогӣ: ${err.message}" }
            )
        }

        logoutBtn.setOnClickListener {
            sessionStore.clearSession()
            refreshUi()
        }

        root.addView(title)
        root.addView(statusText)
        root.addView(phoneInput)
        root.addView(sendOtpBtn)
        root.addView(logoutBtn)
        setContentView(root)

        refreshUi()
    }
}
