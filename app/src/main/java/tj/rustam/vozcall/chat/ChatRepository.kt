package tj.rustam.vozcall.chat

enum class MessageStatus {
    SENDING,
    SENT,
    DELIVERED,
    READ,
    FAILED
}

data class ChatMessage(
    val id: String,
    val threadId: String,
    val senderPhone: String,
    val text: String,
    val timestampEpochMs: Long,
    val isOutgoing: Boolean,
    val status: MessageStatus = MessageStatus.SENDING
)

class ChatRepository {

    private val threads = linkedMapOf<String, MutableList<ChatMessage>>()

    fun sendOutgoingMessage(
        threadId: String,
        senderPhone: String,
        text: String,
        messageId: String = "msg_${System.currentTimeMillis()}"
    ): Result<ChatMessage> {
        val cleanText = text.trim()
        if (cleanText.isEmpty()) {
            return Result.failure(IllegalArgumentException("Паём холӣ буда наметавонад"))
        }

        val message = ChatMessage(
            id = messageId,
            threadId = threadId,
            senderPhone = senderPhone,
            text = cleanText,
            timestampEpochMs = System.currentTimeMillis(),
            isOutgoing = true,
            status = MessageStatus.SENDING
        )

        val list = threads.getOrPut(threadId) { mutableListOf() }
        list.add(message)
        return Result.success(message)
    }

    fun receiveIncomingMessage(message: ChatMessage) {
        val list = threads.getOrPut(message.threadId) { mutableListOf() }
        if (list.none { it.id == message.id }) {
            list.add(message.copy(isOutgoing = false))
        }
    }

    fun updateStatus(threadId: String, messageId: String, newStatus: MessageStatus): Boolean {
        val list = threads[threadId] ?: return false
        val index = list.indexOfFirst { it.id == messageId }
        if (index == -1) return false

        list[index] = list[index].copy(status = newStatus)
        return true
    }

    fun getMessages(threadId: String): List<ChatMessage> {
        return threads[threadId]?.sortedBy { it.timestampEpochMs }.orEmpty()
    }

    fun getActiveThreads(): Map<String, ChatMessage?> {
        return threads.mapValues { (_, list) -> list.maxByOrNull { it.timestampEpochMs } }
    }
}
