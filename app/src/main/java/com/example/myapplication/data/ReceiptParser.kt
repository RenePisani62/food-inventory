package com.example.myapplication.data

object ReceiptParser {

    fun parse(rawText: String): ParsedReceipt {

        // ============================================================
        // RECEIPT PARSER - RETAILER-SPECIFIC STRUCTURED ITEM EXTRACTION
        // ============================================================
        val retailer =
            RetailerDetector.detect(rawText)

        val structuredItems =
            when (retailer) {

                Retailer.WOOLWORTHS ->
                    WoolworthsReceiptParser.extractStructuredItems(rawText)

                Retailer.COLES ->
                    ColesReceiptParser.extractStructuredItems(rawText)

                else ->
                    emptyList()
            }
        val adjustments =
            when (retailer) {

                Retailer.WOOLWORTHS ->
                    WoolworthsReceiptParser.extractAdjustments(rawText)

                else ->
                    emptyList()
            }
        return ParsedReceipt(

            storeName = detectStore(rawText),

            receiptDate = extractReceiptDate(rawText),

            receiptNumber = extractReceiptNumber(rawText),

            totalAmount = extractTotal(rawText),

            itemCount = extractItemCount(rawText),

            products = extractProducts(rawText),

            receiptSource = detectReceiptSource(rawText),

            structuredItems = structuredItems,

            adjustments = adjustments
        )
    }
    fun detectStore(rawText: String): String {

        val text = rawText.lowercase()

        return when {

            "coles" in text -> "Coles"

            "woolworths" in text -> "Woolworths"

            "aldi" in text -> "ALDI"

            else -> "Unknown"

        }
    }

    fun detectReceiptSource(rawText: String): String? {

        val text = rawText.lowercase()

        return when {

            "click & collect" in text ||
                    "click and collect" in text ->
                "CLICK_AND_COLLECT"

            "delivery" in text ->
                "DELIVERY"

            else ->
                "IN_STORE"
        }
    }
    fun extractReceiptDate(rawText: String): String? {
        val retailerDate = when (RetailerDetector.detect(rawText)) {
            Retailer.COLES -> ColesReceiptParser.extractReceiptDate(rawText)
            Retailer.WOOLWORTHS -> WoolworthsReceiptParser.extractReceiptDate(rawText)
            else -> null
        }
        return ReceiptDateResolver.parse(retailerDate)?.toString() ?: ReceiptDateResolver.extract(rawText)
    }
    fun extractTotal(rawText: String): Double? {

        return when (RetailerDetector.detect(rawText)) {

            Retailer.COLES ->
                ColesReceiptParser.extractTotal(rawText)

            Retailer.WOOLWORTHS ->
                WoolworthsReceiptParser.extractTotal(rawText)

            else ->
                null
        }
    }
    fun extractReceiptNumber(rawText: String): String? {

        return when (RetailerDetector.detect(rawText)) {

            Retailer.COLES ->
                ColesReceiptParser.extractReceiptNumber(rawText)

            else ->
                null
        }
    }
    fun extractProducts(rawText: String): List<String> {

        return when (RetailerDetector.detect(rawText)) {

            Retailer.COLES ->
                ColesReceiptParser.extractProducts(rawText)

            Retailer.WOOLWORTHS ->
                WoolworthsReceiptParser.extractProducts(rawText)

            else ->
                emptyList()
        }
    }
    private fun isLikelyProduct(line: String): Boolean {

        val text = line.lowercase()

        if (text.contains("served by")) return false
        if (text.contains("phone")) return false
        if (text.contains("date:")) return false
        if (text.contains("time:")) return false
        if (text.contains("net @")) return false
        if (text.contains("@ $")) return false
        if (text.contains("description")) return false
        if (text.contains("supermarkets")) return false

        return true
    }
    fun extractItemCount(rawText: String): Int? {

        return when (RetailerDetector.detect(rawText)) {

            Retailer.COLES ->
                ColesReceiptParser.extractItemCount(rawText)

            Retailer.WOOLWORTHS ->
                WoolworthsReceiptParser.extractItemCount(rawText)

            else ->
                null
        }
    }
}