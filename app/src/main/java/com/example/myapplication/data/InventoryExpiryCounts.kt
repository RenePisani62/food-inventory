package com.example.myapplication.data

import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class InventoryExpiryCounts(val fresh: Int, val expiring: Int, val expired: Int, val undated: Int)

fun inventoryExpiryCounts(rows: Iterable<Pair<Int, String?>>, today: LocalDate = LocalDate.now()): InventoryExpiryCounts {
    var fresh = 0
    var expiring = 0
    var expired = 0
    var undated = 0
    for ((quantity, date) in rows) {
        if (quantity <= 0) continue
        val expiry = date?.trim()?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        if (expiry == null) { undated += quantity; fresh += quantity; continue }
        val days = ChronoUnit.DAYS.between(today, expiry)
        when {
            days < 0 -> expired += quantity
            days <= 7 -> expiring += quantity
            else -> fresh += quantity
        }
    }
    return InventoryExpiryCounts(fresh, expiring, expired, undated)
}
