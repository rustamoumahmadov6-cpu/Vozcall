package tj.rustam.vozcall.call

enum class CallType {
    AUDIO,
    VIDEO
}

enum class CallState {
    IDLE,
    OUTGOING_RINGING,
    INCOMING_RINGING,
    CONNECTED,
    ENDED
}

data class CallSession(
    val callId: String,
    val peerPhone: String,
    val type: CallType,
    val state: CallState,
    val isMuted: Boolean = false,
    val isSpeakerOn: Boolean = false,
    val isCameraEnabled: Boolean = true,
    val startedAtEpochMs: Long? = null
)

class CallSessionManager {

    private var currentSession: CallSession? = null

    fun getCurrentSession(): CallSession? = currentSession

    fun startOutgoingCall(callId: String, peerPhone: String, type: CallType): CallSession {
        val session = CallSession(
            callId = callId,
            peerPhone = peerPhone,
            type = type,
            state = CallState.OUTGOING_RINGING,
            isSpeakerOn = type == CallType.VIDEO,
            isCameraEnabled = type == CallType.VIDEO
        )
        currentSession = session
        return session
    }

    fun receiveIncomingCall(callId: String, peerPhone: String, type: CallType): CallSession {
        val session = CallSession(
            callId = callId,
            peerPhone = peerPhone,
            type = type,
            state = CallState.INCOMING_RINGING,
            isSpeakerOn = type == CallType.VIDEO,
            isCameraEnabled = type == CallType.VIDEO
        )
        currentSession = session
        return session
    }

    fun acceptCall(): CallSession? {
        val session = currentSession ?: return null
        val connected = session.copy(
            state = CallState.CONNECTED,
            startedAtEpochMs = session.startedAtEpochMs ?: System.currentTimeMillis()
        )
        currentSession = connected
        return connected
    }

    fun toggleMute(): CallSession? {
        val session = currentSession ?: return null
        val updated = session.copy(isMuted = !session.isMuted)
        currentSession = updated
        return updated
    }

    fun toggleSpeaker(): CallSession? {
        val session = currentSession ?: return null
        val updated = session.copy(isSpeakerOn = !session.isSpeakerOn)
        currentSession = updated
        return updated
    }

    fun toggleCamera(): CallSession? {
        val session = currentSession ?: return null
        val updated = session.copy(isCameraEnabled = !session.isCameraEnabled)
        currentSession = updated
        return updated
    }

    fun endCall(): CallSession? {
        val session = currentSession ?: return null
        val ended = session.copy(state = CallState.ENDED)
        currentSession = null
        return ended
    }
}
