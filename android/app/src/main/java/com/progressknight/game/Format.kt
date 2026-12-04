package com.progressknight.game

import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.log10

private val units = listOf("", "k", "M", "B", "T", "q", "Q", "Sx", "Sp", "Oc", "No", "Dc")

/** Short number format: 950, 1.2k, 3.4M ... (same suffixes as the web version). */
fun formatNumber(n: Double): String {
    if (n.isNaN()) return "0"
    if (n.isInfinite()) return "∞"
    val a = abs(n)
    if (a < 1000) {
        return if (a == floor(a)) n.toLong().toString() else String.format(Locale.US, "%.1f", n)
    }
    val tier = (log10(a) / 3).toInt()
    if (tier >= units.size) return String.format(Locale.US, "%.2e", n)
    val scaled = n / Math.pow(10.0, tier * 3.0)
    return String.format(Locale.US, "%.1f", scaled) + units[tier]
}

enum class CoinTier(val suffix: String, val value: Double) {
    Platinum("p", 1e6), Gold("g", 1e4), Silver("s", 1e2), Copper("c", 1.0)
}

data class CoinPart(val tier: CoinTier, val text: String)

/** Splits a coin amount into platinum/gold/silver/copper like the web version's formatCoins. */
fun coinParts(coins: Double): List<CoinPart> {
    var left = floor(coins.coerceAtLeast(0.0))
    val parts = mutableListOf<CoinPart>()
    for (tier in CoinTier.entries) {
        val amount = floor(left / tier.value)
        left -= amount * tier.value
        if (amount > 0) {
            val text = if (tier == CoinTier.Platinum) formatNumber(amount) else amount.toLong().toString()
            parts += CoinPart(tier, text + tier.suffix)
        }
    }
    if (parts.isEmpty()) parts += CoinPart(CoinTier.Copper, "0c")
    return parts
}
