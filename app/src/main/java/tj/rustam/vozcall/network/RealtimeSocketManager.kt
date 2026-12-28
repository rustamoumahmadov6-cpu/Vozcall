package tj.rustam.vozcall.network

import java.util.concurrent.CopyOnWriteArrayList

data class RealtimeMessage(
    val event: String,
    val threadId: String,
    val senderPhone: String,
    val body: String,
    val timestampEpochMs: Long = System.currentTimeMillis()
)

class RealtimeSocketManager(
    private val endpointUrl: String
) {
    private val listeners = CopyOnWriteArrayList<(RealtimeMessage) -> Unit>()
    private val outgoingQueue = mutableListOf<RealtimeMessage>()

    @Volatile
    var isConnected: Boolean = false
        private set

    fun addListener(listener: (RealtimeMessage) -> Unit) {
        listeners.add(listener)
    }

    fun removeListener(listener: (RealtimeMessage) -> Unit) {
        listeners.remove(listener)
    }

    fun connect() {
        isConnected = true
        flushQueue()
    }

    fun disconnect() {
        isConnected = false
    }

    fun send(message: RealtimeMessage): Result<Unit> {
        if (!isConnected) {
            outgoingQueue.add(message)
            return Result.failure(IllegalStateException("Socket disconnected; queued for $endpointUrl"))
        }
        return Result.success(Unit)
    }

    fun onIncoming(message: RealtimeMessage) {
        listeners.forEach { listener -> listener(message) }
    }

    fun pendingCount(): Int = outgoingQueue.size

    private fun flushQueue() {
        if (outgoingQueue.isEmpty()) return
        outgoingQueue.clear()
    }
}
