package com.example.myapplication.data

import java.util.Locale

object RetailerNames {
    fun clean(value: String?): String = value.orEmpty().trim().replace(Regex("\\s+"), " ")
    private fun grouped(value: String?): String {
        val name = clean(value)
        return when {
            name.isBlank() || name.equals("Unknown", true) || name.equals("Unknown retailer", true) -> "Unknown retailer"
            name.equals("Coles", true) || name.startsWith("Coles ", true) -> "Coles"
            name.equals("Woolworths", true) || name.startsWith("Woolworths ", true) -> "Woolworths"
            name.equals("ALDI", true) || name.startsWith("ALDI ", true) -> "ALDI"
            else -> name
        }
    }
    fun key(value: String?): String = grouped(value).lowercase(Locale.ROOT)
    fun labels(values: List<String?>): Map<String, String> = values.map { grouped(it) }
        .groupBy { key(it) }.mapValues { (_, names) -> names.groupingBy { it }.eachCount().entries
            .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key }).first().key }
    fun label(value: String?, labels: Map<String, String>): String = labels[key(value)] ?: grouped(value)
}
