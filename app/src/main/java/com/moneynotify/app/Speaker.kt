package com.moneynotify.app

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/** Doc to bang giong Tieng Viet (can cai giong doc Tieng Viet tren may). */
class Speaker(context: Context) {

    private var tts: TextToSpeech? = null
    private var ready = false
    private val pending = mutableListOf<String>()

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = tts?.setLanguage(Locale("vi", "VN"))
                ready = result != TextToSpeech.LANG_MISSING_DATA &&
                        result != TextToSpeech.LANG_NOT_SUPPORTED
                if (ready) {
                    pending.forEach { tts?.speak(it, TextToSpeech.QUEUE_ADD, null, "money") }
                }
            }
            pending.clear()
        }
    }

    fun speak(text: String) {
        if (ready) {
            tts?.speak(text, TextToSpeech.QUEUE_ADD, null, "money")
        } else {
            pending.add(text)
        }
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
