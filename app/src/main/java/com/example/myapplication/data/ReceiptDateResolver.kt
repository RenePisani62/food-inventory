package com.example.myapplication.data

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle
import java.util.Locale

object ReceiptDateResolver {
    private val numeric = Regex("""^(\d{1,2})[/.-](\d{1,2})[/.-](\d{4}|\d{2})$""")
    private val compact = Regex("""^(\d{1,2})([A-Z]{3})(\d{4}|\d{2})$""")
    private val months = listOf("JAN", "FEB", "MAR", "APR", "MAY", "JUN", "JUL", "AUG", "SEP", "OCT", "NOV", "DEC")
    private fun year(s: String) = s.toInt() + if (s.length == 2) 2000 else 0
    fun parse(value: String?): LocalDate? {
        val text = value?.trim()?.replace(Regex("""(?i)Sept"""), "Sep") ?: return null
        numeric.matchEntire(text)?.let { m ->
            return runCatching { LocalDate.of(year(m.groupValues[3]), m.groupValues[2].toInt(), m.groupValues[1].toInt()) }.getOrNull()
        }
        compact.matchEntire(text.replace(Regex("""\s+"""), "").uppercase(Locale.ENGLISH))?.let { m ->
            return runCatching { LocalDate.of(year(m.groupValues[3]), months.indexOf(m.groupValues[2]) + 1, m.groupValues[1].toInt()) }.getOrNull()
        }
        return listOf("uuuu-MM-dd", "d MMM, uuuu", "d MMM uuuu", "d MMMM uuuu").firstNotNullOfOrNull { pattern ->
            val formatter = java.time.format.DateTimeFormatterBuilder().parseCaseInsensitive().appendPattern(pattern).toFormatter(Locale.ENGLISH).withResolverStyle(ResolverStyle.STRICT)
            runCatching { LocalDate.parse(text, formatter) }.getOrNull()
        }
    }
    private val candidate = Regex("""(?i)\b(?:\d{4}-\d{2}-\d{2}|\d{1,2}[/.-]\d{1,2}[/.-](?:\d{4}|\d{2})|\d{1,2}\s*(?:JAN|FEB|MAR|APR|MAY|JUN|JUL|AUG|SEPT?|OCT|NOV|DEC)\s*(?:\d{4}|\d{2}))\b""")
    fun extract(raw: String): String? {
        val lines = raw.lines()
        val labelled = lines.filter { Regex("""(?i)\bdate\b""").containsMatchIn(it) }
        return (labelled + lines).asSequence().flatMap { candidate.findAll(it) }.mapNotNull { parse(it.value) }.firstOrNull()?.toString()
    }
}
