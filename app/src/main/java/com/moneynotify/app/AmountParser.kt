package com.moneynotify.app

import java.util.Locale

/** Tach so tien nhan duoc tu noi dung thong bao ngan hang. */
object AmountParser {

    // "+1,500,000", "+ 1.500.000 VND", "+500000đ"
    private val plusRegex = Regex("""\+\s?([0-9][0-9.,]*)""")

    // Chuoi co dau tru truoc so tien => tien di ra
    private val minusRegex = Regex("""(^|\s)-\s?[0-9][0-9.,]*""")

    // Truong hop ngan hang khong dung dau +: "nhận 500.000", "cộng 1.000.000"
    private val wordRegex = Regex(
        """(?i)(?:nhận|nhan|cộng|cong|tăng|tang|credited)[^0-9+\-]{0,20}([0-9][0-9.,]{2,})"""
    )

    private val keywords = listOf(
        "số dư", "so du", "sd:", "tk ", "tài khoản", "tai khoan",
        "giao dịch", "giao dich", "gd:", "biến động", "bien dong",
        "chuyển khoản", "chuyen khoan", "nhận tiền", "nhan tien", "vnd", "vnđ"
    )

    /** Noi dung co giong tin nhan ngan hang khong. */
    fun looksLikeBank(text: String): Boolean {
        val t = text.lowercase(Locale.ROOT)
        return keywords.any { t.contains(it) }
    }

    /** Tra ve so tien (VND) neu day la tien VAO, nguoc lai tra ve null. */
    fun parseIncoming(text: String): Long? {
        plusRegex.find(text)?.let { m ->
            toAmount(m.groupValues[1])?.let { return it }
        }
        if (minusRegex.containsMatchIn(text)) return null
        wordRegex.find(text)?.let { m ->
            return toAmount(m.groupValues[1])
        }
        return null
    }

    private fun toAmount(raw: String): Long? {
        val value = raw.filter { it.isDigit() }.toLongOrNull() ?: return null
        return if (value > 0) value else null
    }

    /** "1.500.000 đ" de hien thi. */
    fun display(amount: Long): String =
        String.format(Locale("vi", "VN"), "%,d", amount) + " đ"

    /** "1 triệu 500 nghìn đồng" de doc to. */
    fun spoken(amount: Long): String {
        var rest = amount
        val ty = rest / 1_000_000_000
        rest %= 1_000_000_000
        val trieu = rest / 1_000_000
        rest %= 1_000_000
        val nghin = rest / 1_000
        rest %= 1_000

        val parts = mutableListOf<String>()
        if (ty > 0) parts += "$ty tỷ"
        if (trieu > 0) parts += "$trieu triệu"
        if (nghin > 0) parts += "$nghin nghìn"
        if (rest > 0) parts += "$rest"
        return "Đã nhận " + parts.joinToString(" ") + " đồng"
    }
}
