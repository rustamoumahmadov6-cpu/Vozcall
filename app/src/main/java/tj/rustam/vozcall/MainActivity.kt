package tj.rustam.vozcall

import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import tj.rustam.vozcall.call.CallType
import tj.rustam.vozcall.ui.ChatCallActivity
import tj.rustam.vozcall.ui.ContactsHistoryActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 48, 40, 48)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val titleView = TextView(this).apply {
            text = "VozCall"
            textSize = 28f
            setPadding(0, 0, 0, 12)
        }

        val subtitleView = TextView(this).apply {
            text = "Чат, зангҳои овозӣ ва видеоӣ"
            textSize = 15f
            setPadding(0, 0, 0, 32)
        }

        val contactsBtn = Button(this).apply {
            text = "Контактҳо ва таърихи сӯҳбатҳо"
            setOnClickListener {
                startActivity(Intent(this@MainActivity, ContactsHistoryActivity::class.java))
            }
        }

        val quickCallBtn = Button(this).apply {
            text = "Кушодани экрани чат ва занг"
            setOnClickListener {
                val intent = Intent(this@MainActivity, ChatCallActivity::class.java).apply {
                    putExtra("extra_peer_phone", "+992 90 123 45 67")
                    putExtra("extra_call_type", CallType.AUDIO.name)
                }
                startActivity(intent)
            }
        }

        root.addView(titleView)
        root.addView(subtitleView)
        root.addView(contactsBtn)
        root.addView(quickCallBtn)

        setContentView(root)
    }
}
