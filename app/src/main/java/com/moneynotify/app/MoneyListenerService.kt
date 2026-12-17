package com.moneynotify.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class MoneyListenerService : NotificationListenerService() {

    private lateinit var speaker: Speaker
    private var lastKey = ""
    private var lastTime = 0L

    override fun onCreate() {
        super.onCreate()
        speaker = Speaker(this)
        val channel = NotificationChannel(CHANNEL_ID, "Nhận tiền", NotificationManager.IMPORTANCE_HIGH)
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    override fun onDestroy() {
        speaker.shutdown()
        super.onDestroy()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        // Bo qua thong bao cua chinh app nay
        if (sbn.packageName == packageName) return

        val n = sbn.notification
        if (n.flags and Notification.FLAG_GROUP_SUMMARY != 0) return

        val extras = n.extras
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val big = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString().orEmpty()
        val full = listOf(title, text, big).filter { it.isNotBlank() }.distinct().joinToString(" ")
        if (full.isBlank()) return

        val looksBank = AmountParser.looksLikeBank(full)
        val amount = AmountParser.parseIncoming(full)

        // Khong giong tin ngan hang thi bo qua ngay, khong luu gi ca
        if (!looksBank && amount == null) return

        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        // Chi luu thong bao giong tin ngan hang de ban biet ten goi app can chon
        prefs.edit()
            .putString("last_pkg", sbn.packageName)
            .putString("last_text", full.take(200))
            .apply()

        if (amount == null) return

        val allowed = prefs.getString("packages", "").orEmpty()
            .split(",").map { it.trim() }.filter { it.isNotEmpty() }
        if (allowed.isNotEmpty()) {
            if (sbn.packageName !in allowed) return
        } else if (!looksBank) {
            return // chua chon app: chi bao khi noi dung giong tin ngan hang
        }

        // Chong bao trung (app ngan hang hay cap nhat cung 1 thong bao)
        val key = sbn.packageName + ":" + amount
        val now = System.currentTimeMillis()
        if (key == lastKey && now - lastTime < 15_000) return
        lastKey = key
        lastTime = now

        notifyReceived(amount, full)
        if (prefs.getBoolean("speak", true)) {
            speaker.speak(AmountParser.spoken(amount))
        }
    }

    private fun notifyReceived(amount: Long, detail: String) {
        val notification = Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Nhận tiền: +" + AmountParser.display(amount))
            .setContentText(detail.take(100))
            .setAutoCancel(true)
            .build()
        val id = (System.currentTimeMillis() % Int.MAX_VALUE).toInt()
        getSystemService(NotificationManager::class.java).notify(id, notification)
    }

    companion object {
        private const val CHANNEL_ID = "money_in"
    }
}
