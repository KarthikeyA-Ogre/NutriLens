package com.example.nutrilens.core

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

object DateUtils {
    private val ISO_FORMAT: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val DISPLAY_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault())
    private val SHORT_DAY_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE", Locale.getDefault())
    private val SHORT_DATE_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("M/d", Locale.getDefault())

    fun todayIso(): String = LocalDate.now().format(ISO_FORMAT)

    fun toIso(date: LocalDate): String = date.format(ISO_FORMAT)

    fun fromIso(iso: String): LocalDate =
        runCatching { LocalDate.parse(iso, ISO_FORMAT) }.getOrDefault(LocalDate.now())

    fun formatDisplay(iso: String): String {
        val date = fromIso(iso)
        return when (date) {
            LocalDate.now() -> "Today, ${date.format(DateTimeFormatter.ofPattern("MMM d", Locale.getDefault()))}"
            LocalDate.now().minusDays(1) -> "Yesterday, ${date.format(DateTimeFormatter.ofPattern("MMM d", Locale.getDefault()))}"
            LocalDate.now().plusDays(1) -> "Tomorrow, ${date.format(DateTimeFormatter.ofPattern("MMM d", Locale.getDefault()))}"
            else -> date.format(DISPLAY_FORMAT)
        }
    }

    fun formatShortDay(iso: String): String = fromIso(iso).format(SHORT_DAY_FORMAT)

    fun formatShortDate(iso: String): String = fromIso(iso).format(SHORT_DATE_FORMAT)

    fun lastNDaysIso(days: Int, endDate: LocalDate = LocalDate.now()): List<String> =
        ((days - 1) downTo 0).map { offset -> endDate.minusDays(offset.toLong()).format(ISO_FORMAT) }

    fun shiftDays(iso: String, delta: Long): String = fromIso(iso).plusDays(delta).format(ISO_FORMAT)
}
