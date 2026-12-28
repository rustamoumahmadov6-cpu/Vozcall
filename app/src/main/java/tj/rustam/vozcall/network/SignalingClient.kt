package tj.rustam.vozcall.network

import tj.rustam.vozcall.core.AppConfig

enum class ConnectionState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    RECONNECTING
}

data class SignalEvent(
    val type: String,
    val payloadJson: String
)

class SignalingClient(
    private val socketUrl: String = AppConfig.SIGNALING_WS_URL
) {
    private var state: ConnectionState = ConnectionState.DISCONNECTED
    private var authToken: String? = null
    private val listeners = mutableListOf<(SignalEvent) -> Unit>()

    fun currentState(): ConnectionState = state

    fun addListener(listener: (SignalEvent) -> Unit) {
        listeners.add(listener)
    }

    fun connect(token: String) {
        authToken = token
        state = ConnectionState.CONNECTING
        // Дар марҳилаи навбатӣ WebSocket ба $socketUrl пайваст мешавад
        state = ConnectionState.CONNECTED
    }

    fun send(type: String, payloadJson: String): Result<Unit> {
        if (state != ConnectionState.CONNECTED || authToken.isNullOrBlank()) {
            return Result.failure(IllegalStateException("WebSocket пайваст нест"))
        }
        return Result.success(Unit)
    }

    fun dispatchIncoming(event: SignalEvent) {
        listeners.forEach { it(event) }
    }

    fun disconnect() {
        authToken = null
        state = ConnectionState.DISCONNECTED
    }
}
