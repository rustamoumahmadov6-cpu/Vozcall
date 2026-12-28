package tj.rustam.vozcall.auth

import tj.rustam.vozcall.core.AppConfig

data class AuthSession(
    val phoneNumber: String,
    val sessionToken: String,
    val expiresAtEpochSec: Long
)

class PhoneAuthService(
    private val apiBaseUrl: String = AppConfig.API_BASE_URL
) {
    fun normalizePhone(rawInput: String): String {
        val digits = rawInput.filter { it.isDigit() }
        if (digits.isEmpty()) return ""
        return when {
            digits.startsWith("992") -> "+$digits"
            digits.startsWith("0") -> "${AppConfig.DEFAULT_COUNTRY_CODE}${digits.drop(1)}"
            else -> "${AppConfig.DEFAULT_COUNTRY_CODE}$digits"
        }
    }

    fun isValidTajikPhone(normalizedPhone: String): Boolean {
        return Regex("^\\+992\\d{9}$").matches(normalizedPhone)
    }

    fun requestOtp(rawPhone: String): Result<String> {
        val normalized = normalizePhone(rawPhone)
        if (!isValidTajikPhone(normalized)) {
            return Result.failure(IllegalArgumentException("Рақами телефон нодуруст аст (намуна: +992901234567)"))
        }
        // Дар марҳилаи навбатӣ ба $apiBaseUrl/auth/request-otp бо OkHttp/Retrofit фиристода мешавад
        return Result.success(normalized)
    }

    fun verifyOtp(rawPhone: String, otpCode: String): Result<AuthSession> {
        val normalized = normalizePhone(rawPhone)
        val cleanOtp = otpCode.trim()
        if (!isValidTajikPhone(normalized)) {
            return Result.failure(IllegalArgumentException("Рақами телефон нодуруст аст"))
        }
        if (cleanOtp.length != AppConfig.OTP_LENGTH || !cleanOtp.all { it.isDigit() }) {
            return Result.failure(IllegalArgumentException("Рамзи OTP бояд ${AppConfig.OTP_LENGTH} рақам бошад"))
        }

        val session = AuthSession(
            phoneNumber = normalized,
            sessionToken = "pending_server_token",
            expiresAtEpochSec = (System.currentTimeMillis() / 1000L) + 86_400L
        )
        return Result.success(session)
    }
}
