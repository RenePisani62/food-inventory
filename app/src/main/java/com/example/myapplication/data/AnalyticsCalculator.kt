package com.example.myapplication.data

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class AnalyticsPeriod {
    LAST_30_DAYS,
    LAST_3_MONTHS,
    LAST_6_MONTHS,
    LAST_12_MONTHS,
    ALL_TIME
}

object AnalyticsCalculator {

    private val receiptDateFormatter =
        DateTimeFormatter.ofPattern(
            "d MMM yyyy",
            Locale.ENGLISH
        )

    private val longReceiptDateFormatter =
        DateTimeFormatter.ofPattern(
            "d MMMM yyyy",
            Locale.ENGLISH
        )

    // Receipt dates are stored by MainActivity as e.g. "24 Sep, 2026".
    private val commaReceiptDateFormatter =
        DateTimeFormatter.ofPattern("d MMM, uuuu", Locale.ENGLISH)

    private val numericReceiptDateFormatter =
        DateTimeFormatter.ofPattern("d/M/uuuu", Locale.ENGLISH)

       fun calculate(
        receipts: List<ReceiptEntity>,
        receiptItems: List<ReceiptItemEntity>,
        period: AnalyticsPeriod,
        today: LocalDate = LocalDate.now()
    ): AnalyticsSummary {

        val startDate =
            when (period) {
                AnalyticsPeriod.LAST_30_DAYS ->
                    today.minusDays(30)

                AnalyticsPeriod.LAST_3_MONTHS ->
                    today.minusMonths(3)

                AnalyticsPeriod.LAST_6_MONTHS ->
                    today.minusMonths(6)

                AnalyticsPeriod.LAST_12_MONTHS ->
                    today.minusMonths(12)

                AnalyticsPeriod.ALL_TIME ->
                    null
            }

        val filteredReceipts =
            receipts.filter { receipt ->

                val receiptDate =
                    parseReceiptDate(
                        receipt.receiptDate
                    )

                when {
                    period == AnalyticsPeriod.ALL_TIME ->
                        true

                    receiptDate == null ->
                        false

                    startDate == null ->
                        true

                    else ->
                        !receiptDate.isBefore(startDate) &&
                                !receiptDate.isAfter(today)
                }
            }

        val includedReceiptIds =
            filteredReceipts
                .map { it.id.toLong() }
                .toSet()

        val filteredItems =
            receiptItems.filter { item ->
                item.receiptId in includedReceiptIds
            }

        // Official receipt total is preferred. OCR receipts without one
        // contribute the sum of their saved recognised product prices.
        // Each receipt is processed exactly once; receipt item prices are
        // only a fallback, never added to an existing official total.
        val itemsByReceiptId = receiptItems.groupBy { it.receiptId }

        fun effectiveTotal(receipt: ReceiptEntity): Double? =
            receipt.totalAmount ?: itemsByReceiptId[receipt.id.toLong()]
                ?.mapNotNull { it.totalPrice }
                ?.takeIf { it.isNotEmpty() }
                ?.sum()

        val totalSpend =
            filteredReceipts
                .mapNotNull { effectiveTotal(it) }
                .sum()

        val retailerNames = RetailerNames.labels(receipts.map { it.storeName })
        val retailerSpend =
            filteredReceipts
                .filter {
                    !it.storeName.isNullOrBlank() &&
                            effectiveTotal(it) != null
                }
                .groupBy {
                    RetailerNames.label(it.storeName, retailerNames)
                }
                .map { (retailer, retailerReceipts) ->
                    RetailerSpend(
                        retailer = retailer,
                        amount = retailerReceipts
                            .mapNotNull { effectiveTotal(it) }
                            .sum()
                    )
                }
                .sortedByDescending {
                    it.amount
                }

        val productSpend =
            filteredItems
                .filter {
                    it.productName.isNotBlank() &&
                            it.totalPrice != null
                }
                .groupBy {
                    it.productName
                        .trim()
                        .lowercase()
                }
                .map { (_, productItems) ->

                    val displayName =
                        productItems
                            .first()
                            .productName
                            .trim()

                    ProductSpend(
                        productName = displayName,
                        amount = productItems
                            .mapNotNull { it.totalPrice }
                            .sum()
                    )
                }
                .sortedByDescending {
                    it.amount
                }

           val includedReceiptDates =
               filteredReceipts
                   .mapNotNull { receipt ->
                       parseReceiptDate(
                           receipt.receiptDate
                       )
                   }

           val earliestReceiptDate =
               includedReceiptDates.minOrNull()

           val latestReceiptDate =
               includedReceiptDates.maxOrNull()
           val monthlySpendBase =
               filteredReceipts
                   .mapNotNull { receipt ->

                       val receiptDate =
                           parseReceiptDate(
                               receipt.receiptDate
                           )

                       val totalAmount =
                           effectiveTotal(receipt)

                       if (
                           receiptDate == null ||
                           totalAmount == null
                       ) {
                           null
                       } else {
                           Triple(
                               receiptDate.year,
                               receiptDate.monthValue,
                               totalAmount
                           )
                       }
                   }
                   .groupBy { entry ->
                       entry.first to entry.second
                   }
                   .map { (yearMonth, entries) ->

                       MonthlySpend(
                           year = yearMonth.first,
                           month = yearMonth.second,
                           amount =
                               entries.sumOf { entry ->
                                   entry.third
                               },
                           receiptCount =
                               entries.size
                       )
                   }
                   .sortedWith(
                       compareBy<MonthlySpend> {
                           it.year
                       }.thenBy {
                           it.month
                       }
                   )

           val monthlySpend =
               monthlySpendBase.map { currentMonth ->

                   val currentDate =
                       LocalDate.of(
                           currentMonth.year,
                           currentMonth.month,
                           1
                       )

                   val previousDate =
                       currentDate.minusMonths(1)

                   val previousMonth =
                       monthlySpendBase.firstOrNull { candidate ->
                           candidate.year == previousDate.year &&
                                   candidate.month == previousDate.monthValue
                       }

                   if (previousMonth == null) {

                       currentMonth

                   } else {

                       val change =
                           currentMonth.amount -
                                   previousMonth.amount

                       val percentChange =
                           if (previousMonth.amount == 0.0) {
                               null
                           } else {
                               (change / previousMonth.amount) * 100.0
                           }

                       currentMonth.copy(
                           previousMonthChange = change,
                           previousMonthPercentChange =
                               percentChange
                       )
                   }
               }

           return AnalyticsSummary(
               totalSpend = totalSpend,
               receiptCount = filteredReceipts.size,
               retailerSpend = retailerSpend,
               productSpend = productSpend,
               earliestReceiptDate = earliestReceiptDate,
               latestReceiptDate = latestReceiptDate,
               monthlySpend = monthlySpend
           )
    }

    fun parseReceiptDate(value: String?): LocalDate? = ReceiptDateResolver.parse(value)
}
