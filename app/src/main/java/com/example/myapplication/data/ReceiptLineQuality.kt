package com.example.myapplication.data

import java.util.Locale

/** Conservative exact-label exclusions; do not match arbitrary product substrings. */
object ReceiptLineQuality {
    private val nonProducts = setOf(
        "change", "change due", "cash change", "cash tendered", "cash received",
        "cash payment", "cash out", "cashout", "eftpos", "eftpos payment",
        "card payment", "credit card payment", "debit card payment", "payment total",
        "subtotal", "sub total", "total", "total amount", "amount due", "gst", "total gst",
        "gst total", "total savings", "discount total", "rounding", "cash rounding"
    )
    fun isMerchandise(name: String): Boolean {
        val key = name.trim().lowercase(Locale.ROOT).trimEnd(':').trim()
            .replace(Regex("\\s+"), " ")
        // Currency suffixes occur on payment labels in retailer receipts.
        val withoutCurrency = key.replace(Regex("""\s*(?:aud\s*\$?|a\$|\$)\s*$"""), "")
            .trimEnd(':').trim()
        return key !in nonProducts && withoutCurrency !in nonProducts
    }
}
