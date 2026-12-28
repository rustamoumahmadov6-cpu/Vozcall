package tj.rustam.vozcall.ui

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import tj.rustam.vozcall.call.CallType

data class ContactThread(
    val name: String,
    val phone: String,
    val lastMessage: String,
    val lastTime: String,
    val missedOrCallType: String
)

class ContactsHistoryActivity : AppCompatActivity() {

    private val allThreads = listOf(
        ContactThread("Фаррух", "+992 90 123 45 67", "Пас аз 5 дақиқа занг мезанам", "22:40", "AUDIO"),
        ContactThread("Мадина", "+992 93 555 01 12", "Ҳуҷҷатҳоро фиристодам", "21:15", "CHAT"),
        ContactThread("Комрон", "+992 98 700 22 99", "Занги видеоии беҷавоб", "19:05", "VIDEO"),
        ContactThread("Нигора", "+992 55 888 33 44", "Хуб, дар роҳам", "Дирӯз", "AUDIO")
    )

    private lateinit var listContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 36, 36, 36)
        }

        val titleView = TextView(this).apply {
            text = "Контактҳо ва таърихи сӯҳбатҳо"
            textSize = 22f
            setPadding(0, 0, 0, 20)
        }
        root.addView(titleView)

        val searchInput = EditText(this).apply {
            hint = "Ҷустуҷӯ аз рӯи ном ё рақам..."
            setPadding(24, 20, 24, 20)
        }
        root.addView(searchInput)

        val customPhoneInput = EditText(this).apply {
            hint = "Рақами нав (масалан: +992 91 000 00 00)"
            setPadding(24, 20, 24, 20)
        }
        root.addView(customPhoneInput)

        val startCustomBtn = Button(this).apply {
            text = "Кушодани чат бо рақами нав"
            setOnClickListener {
                val target = customPhoneInput.text.toString().trim().ifEmpty { "+992 90 000 00 00" }
                openChatCall(target, CallType.AUDIO)
            }
        }
        root.addView(startCustomBtn)

        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        listContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 24, 0, 0)
        }
        scrollView.addView(listContainer)
        root.addView(scrollView)

        setContentView(root)

        renderThreads(allThreads)

        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val q = s?.toString()?.trim()?.lowercase().orEmpty()
                val filtered = if (q.isEmpty()) {
                    allThreads
                } else {
                    allThreads.filter {
                        it.name.lowercase().contains(q) || it.phone.lowercase().contains(q)
                    }
                }
                renderThreads(filtered)
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })
    }

    private fun renderThreads(threads: List<ContactThread>) {
        listContainer.removeAllViews()
        if (threads.isEmpty()) {
            listContainer.addView(TextView(this).apply {
                text = "Ягон сӯҳбат ё контакт ёфт нашуд."
                setPadding(12, 24, 12, 24)
            })
            return
        }

        threads.forEach { thread ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(24, 20, 24, 20)
            }

            val header = TextView(this).apply {
                text = "${thread.name} • ${thread.phone} (${thread.lastTime})"
                textSize = 16f
            }
            val sub = TextView(this).apply {
                text = "[${thread.missedOrCallType}] ${thread.lastMessage}"
                setPadding(0, 6, 0, 12)
            }

            val actionsRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }

            val chatBtn = Button(this).apply {
                text = "Чат"
                setOnClickListener { openChatCall(thread.phone, CallType.AUDIO) }
            }
            val audioBtn = Button(this).apply {
                text = "Занг"
                setOnClickListener { openChatCall(thread.phone, CallType.AUDIO) }
            }
            val videoBtn = Button(this).apply {
                text = "Видео"
                setOnClickListener { openChatCall(thread.phone, CallType.VIDEO) }
            }

            actionsRow.addView(chatBtn)
            actionsRow.addView(audioBtn)
            actionsRow.addView(videoBtn)

            card.addView(header)
            card.addView(sub)
            card.addView(actionsRow)
            listContainer.addView(card)
        }
    }

    private fun openChatCall(peerPhone: String, callType: CallType) {
        val intent = Intent(this, ChatCallActivity::class.java).apply {
            putExtra("extra_peer_phone", peerPhone)
            putExtra("extra_call_type", callType.name)
        }
        startActivity(intent)
    }
}
