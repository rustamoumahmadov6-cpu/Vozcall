package tj.rustam.vozcall.core

object AppConfig {
    const val APP_NAME = "Vozcall"
    const val PACKAGE_ID = "tj.rustam.vozcall"
    const val DEFAULT_COUNTRY_CODE = "+992"

    // Суроғаҳои бэкенд (баъдтар бо сервери воқеии худ иваз мекунед)
    const val API_BASE_URL = "https://api.vozcall.example.com/"
    const val SIGNALING_WS_URL = "wss://signal.vozcall.example.com/ws"

    // STUN / TURN барои зангҳои WebRTC дар шабакаҳои мобилӣ (4G/Wi-Fi)
    const val STUN_SERVER_URL = "stun:stun.l.google.com:19302"
    const val TURN_SERVER_URL = "turn:turn.vozcall.example.com:3478"
    const val TURN_USERNAME = "vozcall_user"
    const val TURN_CREDENTIAL = "change_me_in_prod"

    // Маҳдудиятҳои занг ва файл
    const val OTP_LENGTH = 6
    const val MAX_MEDIA_SIZE_MB = 50
    const val CALL_RING_TIMEOUT_SEC = 45
}
