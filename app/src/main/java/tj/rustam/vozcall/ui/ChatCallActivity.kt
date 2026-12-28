package tj.rustam.vozcall.ui

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import tj.rustam.vozcall.call.CallSessionManager
import tj.rustam.vozcall.call.CallType
import tj.rustam.vozcall.chat.ChatRepository
import tj.rustam.vozcall.network.SignalingClient

class ChatCallActivity : AppCompatActivity() {

    private val chatRepository = ChatRepository()
    private val callManager = CallSessionManager()
    private val signalingClient = SignalingClient()

    private val activeThreadId = "thread_default"
    private val myPhone = "+992000000000"

    private lateinit var peerInput: EditText
    private lateinit var messageInput: EditText
    private lateinit var messagesView: TextView
    private lateinit var callStatusView: TextView
    private lateinit var scrollView: ScrollView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        signalingClient.connect(token = "session_token")

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A"))
            setPadding(24, 24, 24, 24)
        }

        val titleView = TextView(this).apply {
            text = "VozCall — Чат ва Занг"
            textSize = 20f
            setTextColor(Color.WHITE)
        }
        root.addView(titleView)

        peerInput = EditText(this).apply {
            hint = "Рақами ҳамсӯҳбат (масалан +992900000000)"
            setText("+992900000000")
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
        }
        root.addView(peerInput)

        // Панели занг
        val callRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val audioCallBtn = Button(this).apply { text = "Овозӣ" }
        val videoCallBtn = Button(this).apply { text = "Видеоӣ" }
        val muteBtn = Button(this).apply { text = "Mute" }
        val endCallBtn = Button(this).apply { text = "Қатъ" }

        callRow.addView(audioCallBtn)
        callRow.addView(videoCallBtn)
        callRow.addView(muteBtn)
        callRow.addView(endCallBtn)
        root.addView(callRow)

        callStatusView = TextView(this).apply {
            text = "Ҳолати занг: IDLE"
            setTextColor(Color.parseColor("#38BDF8"))
            setPadding(0, 12, 0, 12)
        }
        root.addView(callStatusView)

        // Таърихи паёмҳо
        messagesView = TextView(this).apply {
            text = "Паёмҳо ҳоло нестанд."
            setTextColor(Color.parseColor("#E2E8F0"))
            textSize = 15f
        }
        scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
            addView(messagesView)
        }
        root.addView(scrollView)

        // Сатри фиристодани паём
        val sendRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        messageInput = EditText(this).apply {
            hint = "Паём нависед..."
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val sendBtn = Button(this).apply { text = "Фиристодан" }
        sendRow.addView(messageInput)
        sendRow.addView(sendBtn)
        root.addView(sendRow)

        setContentView(root)

        audioCallBtn.setOnClickListener { startCall(CallType.AUDIO) }
        videoCallBtn.setOnClickListener { startCall(CallType.VIDEO) }
        muteBtn.setOnClickListener {
            val updated = callManager.toggleMute()
            callStatusView.text = if (updated == null) {
                "Ҳолати занг: IDLE"
            } else {
                "Занг: ${updated.state} | Mute: ${updated.isMuted}"
            }
        }
        endCallBtn.setOnClickListener {
            callManager.endCall()
            callStatusView.text = "Ҳолати занг: ENDED"
        }

        sendBtn.setOnClickListener {
            val text = messageInput.text.toString()
            val result = chatRepository.sendOutgoingMessage(
                threadId = activeThreadId,
                senderPhone = myPhone,
                text = text
            )
            if (result.isSuccess) {
                val msg = result.getOrThrow()
                signalingClient.send("chat.message", msg.text)
                chatRepository.updateStatus(activeThreadId, msg.id, tj.rustam.vozcall.chat.MessageStatus.SENT)
                messageInput.text.clear()
                renderMessages()
            }
        }
    }

    private fun startCall(type: CallType) {
        val peer = peerInput.text.toString().ifBlank { "+992900000000" }
        val callId = "call_${System.currentTimeMillis()}"
        val session = callManager.startOutgoingCall(callId, peer, type)
        signalingClient.send("call.invite", "$callId:$peer:$type")
        callStatusView.text = "Занг ба $peer (${session.type}): ${session.state}"
    }

    private fun renderMessages() {
        val list = chatRepository.getMessages(activeThreadId)
        messagesView.text = list.joinToString("\n\n") { msg ->
            val prefix = if (msg.isOutgoing) "Ман" else msg.senderPhone
            "$prefix: ${msg.text} [${msg.status}]"
        }
        scrollView.post { scrollView.fullScroll(ScrollView.FOCUS_DOWN) }
    }
}
