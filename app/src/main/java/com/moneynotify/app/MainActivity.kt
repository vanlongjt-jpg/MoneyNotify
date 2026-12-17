package com.moneynotify.app

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var lastSeen: TextView
    private lateinit var packagesInput: EditText
    private var speaker: Speaker? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        val pad = (16 * resources.displayMetrics.density).toInt()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }

        fun label(t: String) = TextView(this).apply {
            text = t
            textSize = 15f
            setPadding(0, pad / 2, 0, pad / 4)
        }

        fun button(t: String, onClick: () -> Unit) = Button(this).apply {
            text = t
            setOnClickListener { onClick() }
        }

        root.addView(TextView(this).apply { text = "Báo tiền về"; textSize = 24f })

        status = label("")
        root.addView(status)

        root.addView(button("1. Cấp quyền đọc thông báo") {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        })
        root.addView(button("2. Cho phép app hiện thông báo") { requestPostNotifications() })

        root.addView(Switch(this).apply {
            text = "Đọc to số tiền nhận được"
            isChecked = prefs.getBoolean("speak", true)
            setOnCheckedChangeListener { _, checked ->
                prefs.edit().putBoolean("speak", checked).apply()
            }
        })

        root.addView(button("Thử giọng đọc") {
            if (speaker == null) speaker = Speaker(this)
            speaker?.speak(AmountParser.spoken(1_500_000))
        })

        root.addView(label("Tên gói app ngân hàng (cách nhau dấu phẩy). Để trống = mọi app, nhưng chỉ báo khi nội dung giống tin nhắn ngân hàng."))
        packagesInput = EditText(this).apply {
            setText(prefs.getString("packages", ""))
            hint = "ví dụ: com.example.bank"
        }
        root.addView(packagesInput)

        root.addView(button("Lưu danh sách app") {
            prefs.edit().putString("packages", packagesInput.text.toString().trim()).apply()
            Toast.makeText(this, "Đã lưu", Toast.LENGTH_SHORT).show()
        })

        root.addView(label("Thông báo giống tin ngân hàng gần nhất app thấy:"))
        lastSeen = TextView(this)
        root.addView(lastSeen)

        root.addView(button("Làm mới") { refresh() })

        root.addView(button("Thêm app vừa thấy vào danh sách") {
            val pkg = prefs.getString("last_pkg", null)
            if (pkg != null) {
                val list = packagesInput.text.toString().split(",")
                    .map { it.trim() }.filter { it.isNotEmpty() }.toMutableList()
                if (!list.contains(pkg)) list.add(pkg)
                packagesInput.setText(list.joinToString(","))
            }
        })

        setContentView(ScrollView(this).apply { addView(root) })
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    override fun onDestroy() {
        speaker?.shutdown()
        super.onDestroy()
    }

    private fun refresh() {
        val enabledList = Settings.Secure.getString(contentResolver, "enabled_notification_listeners")
        val enabled = enabledList?.contains(packageName) == true
        status.text = if (enabled) {
            "Trạng thái: ĐÃ bật quyền đọc thông báo"
        } else {
            "Trạng thái: CHƯA bật quyền đọc thông báo"
        }

        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        val pkg = prefs.getString("last_pkg", null)
        lastSeen.text = if (pkg == null) {
            "(chưa có)"
        } else {
            pkg + "\n" + prefs.getString("last_text", "")
        }
    }

    private fun requestPostNotifications() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        } else {
            Toast.makeText(this, "Đã được phép", Toast.LENGTH_SHORT).show()
        }
    }
}
