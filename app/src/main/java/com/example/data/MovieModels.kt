package com.example.data

import androidx.annotation.DrawableRes

object PaymentConstants {
    const val MERCHANT_PHONE = "0791008481"
    const val MERCHANT_NAME = "Brian Movie Hub"
    const val MIN_PAYMENT_UGX = 1000
    const val MTN_USSD_CODE = "*165*3#"
    const val AIRTEL_USSD_CODE = "*185*9#"
}

enum class MobileMoneyProvider(
    val displayName: String,
    val shortName: String,
    val ussdCode: String,
    val acceptedPrefixes: List<String>,
) {
    MTN(
        displayName = "MTN MoMo",
        shortName = "MTN",
        ussdCode = "*165*3#",
        acceptedPrefixes = listOf("077", "078", "076"),
    ),
    AIRTEL(
        displayName = "Airtel Money",
        shortName = "Airtel",
        ussdCode = "*185*9#",
        acceptedPrefixes = listOf("075", "070", "074"),
    ),
}

enum class TransactionStatus(val label: String) {
    PENDING("Pending"),
    CONFIRMED("Confirmed"),
    FAILED("Failed"),
    CANCELLED("Cancelled"),
}

data class PaymentPlan(
    val id: String,
    val title: String,
    val subtitle: String,
    val amountUgx: Int,
    val badge: String? = null,
    val unlocksAll: Boolean = false,
)

data class Movie(
    val id: String,
    val title: String,
    val subtitle: String,
    val vjName: String,
    val language: String,
    val genre: String,
    val year: Int,
    val durationMinutes: Int,
    val rating: Double,
    val priceUgx: Int,
    @DrawableRes val posterRes: Int,
    @DrawableRes val bannerRes: Int,
    val synopsis: String,
    val cast: List<String>,
    val quality: String,
    val isFeatured: Boolean = false,
    val isTrending: Boolean = false,
    val accentHue: Long = 0xFFF5B82E,
)

object Formatters {
    fun formatUgx(amount: Int): String {
        val text = amount.toString()
        val builder = StringBuilder()
        var count = 0
        for (i in text.length - 1 downTo 0) {
            builder.append(text[i])
            count++
            if (count % 3 == 0 && i != 0) {
                builder.append(',')
            }
        }
        return builder.reverse().toString()
    }

    fun isValidUgandaPhone(raw: String): Boolean {
        val cleaned = raw.filter { it.isDigit() }
        return cleaned.length == 10 && cleaned.startsWith("07")
    }

    fun normalizePhone(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return when {
            digits.startsWith("256") && digits.length == 12 -> "0${digits.substring(3)}"
            else -> digits
        }
    }

    fun suggestProvider(rawPhone: String): MobileMoneyProvider? {
        val phone = normalizePhone(rawPhone)
        return MobileMoneyProvider.entries.firstOrNull { provider ->
            provider.acceptedPrefixes.any { phone.startsWith(it) }
        }
    }
}
