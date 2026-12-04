package com.aura.island.model

import java.util.Locale

enum class NepaliPaymentProvider(
    val displayName: String,
    val shortCode: String,
    val brandColorArgb: Long,
    val packagePrefixes: List<String>
) {
    ESEWA("eSewa", "eS", 0xFF60BB46L, listOf("com.f1soft.esewa")),
    KHALTI("Khalti", "Kh", 0xFF5C2D91L, listOf("com.khalti")),
    IME_PAY("IME Pay", "IME", 0xFFE11D48L, listOf("com.imepay", "com.swifttechnology.imepay")),
    FONEPAY("Fonepay", "Fp", 0xFFDC2626L, listOf("com.fonepay")),
    CONNECT_IPS("connectIPS", "cIPS", 0xFF0284C7L, listOf("com.nchl.connectips"))
}

enum class PaymentDirection {
    SENT,
    RECEIVED
}

object NepaliPaymentParser {

    private val amountRegex = Regex("""(?:Rs\.?|NPR)\s*([0-9,]+(?:\.[0-9]{1,2})?)""", RegexOption.IGNORE_CASE)
    private val receivedKeywords = listOf("received", "credited", "deposited", "cashback", "refund")
    private val sentKeywords = listOf("paid", "sent", "transferred", "payment successful", "debited", "topup", "recharge")

    fun parseNotification(
        packageName: String,
        title: String,
        text: String
    ): TransientAlert.PaymentAlert? {
        val combined = "$title $text"
        val lower = combined.lowercase(Locale.ROOT)

        val provider = NepaliPaymentProvider.entries.firstOrNull { p ->
            p.packagePrefixes.any { prefix -> packageName.startsWith(prefix, ignoreCase = true) }
        } ?: NepaliPaymentProvider.entries.firstOrNull { p ->
            lower.contains(p.displayName.lowercase(Locale.ROOT))
        } ?: return null

        val isReceived = receivedKeywords.any { lower.contains(it) }
        val isSent = sentKeywords.any { lower.contains(it) }
        if (!isReceived && !isSent) return null

        val direction = if (isReceived) PaymentDirection.RECEIVED else PaymentDirection.SENT
        val match = amountRegex.find(combined)
        val amountText = match?.let { "Rs. ${it.groupValues[1]}" } ?: "NPR"

        val counterparty = extractCounterparty(text).ifBlank {
            if (direction == PaymentDirection.RECEIVED) "Incoming Transfer" else provider.displayName
        }

        return TransientAlert.PaymentAlert(
            provider = provider,
            direction = direction,
            amountText = amountText,
            counterparty = counterparty
        )
    }

    private fun extractCounterparty(text: String): String {
        val fromMatch = Regex("""(?:from|to|at)\s+([A-Za-z0-9 ._-]{2,28})""", RegexOption.IGNORE_CASE).find(text)
        return fromMatch?.groupValues?.getOrNull(1)?.trim()?.trimEnd('.') ?: ""
    }
}
