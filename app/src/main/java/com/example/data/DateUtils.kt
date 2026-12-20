package com.example.data

import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToLong

/**
 * Utilitas tanggal berbasis [Calendar] (kompatibel minSdk 24, tanpa desugaring java.time).
 * Format tanggal yang dipakai di aplikasi: "12 Jan 2026" (bulan singkat Indonesia)
 * atau "03/07/2027" (dd/MM/yyyy) dari form Tambah Aset.
 */
private val ID_MONTHS = listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")

private val MONTH_ALIASES = mapOf(
    "agt" to 7,
    "aug" to 7,
    "may" to 4,
    "oct" to 9,
    "dec" to 11
)

private const val DAY_MILLIS = 24L * 60L * 60L * 1000L

/** Mengubah epoch millis menjadi label tanggal Indonesia, mis. "19 Des 2026". */
fun Long.toIndoDateLabel(): String {
    val cal = Calendar.getInstance().apply { timeInMillis = this@toIndoDateLabel }
    return String.format(
        Locale.US,
        "%02d %s %d",
        cal.get(Calendar.DAY_OF_MONTH),
        ID_MONTHS[cal.get(Calendar.MONTH)],
        cal.get(Calendar.YEAR)
    )
}

/**
 * Parsing label tanggal ("12 Jan 2026" atau "03/07/2027") menjadi epoch millis (00:00 waktu lokal).
 * Mengembalikan null bila format tidak dikenali, sehingga pemanggil wajib menangani null secara eksplisit.
 */
fun String.parseIndoDateOrNull(): Long? {
    val raw = trim()
    if (raw.isEmpty()) return null

    val numeric = raw.split("/", "-")
    if (numeric.size == 3 && numeric.all { part -> part.isNotEmpty() && part.all(Char::isDigit) }) {
        val day = numeric[0].toIntOrNull() ?: return null
        val month = numeric[1].toIntOrNull() ?: return null
        val year = numeric[2].toIntOrNull() ?: return null
        return calendarMillisOrNull(year, month - 1, day)
    }

    val parts = raw.split(Regex("\\s+"))
    if (parts.size != 3) return null
    val day = parts[0].toIntOrNull() ?: return null
    val year = parts[2].toIntOrNull() ?: return null
    val key = parts[1].lowercase(Locale.ROOT).take(3)
    val month = ID_MONTHS.indexOfFirst { it.lowercase(Locale.ROOT) == key }
        .takeIf { it >= 0 }
        ?: MONTH_ALIASES[key]
        ?: return null
    return calendarMillisOrNull(year, month, day)
}

/** Menambah [months] bulan ke epoch millis ini. */
fun Long.plusMonths(months: Int): Long =
    Calendar.getInstance().apply {
        timeInMillis = this@plusMonths
        add(Calendar.MONTH, months)
    }.timeInMillis

/** Selisih hari kalender dari [fromMillis] ke [toMillis] (negatif bila [toMillis] sudah lewat). */
fun daysBetween(fromMillis: Long, toMillis: Long): Long =
    ((startOfDay(toMillis) - startOfDay(fromMillis)).toDouble() / DAY_MILLIS).roundToLong()

private fun startOfDay(millis: Long): Long =
    Calendar.getInstance().apply {
        timeInMillis = millis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

private fun calendarMillisOrNull(year: Int, month: Int, day: Int): Long? {
    if (month !in 0..11 || day !in 1..31 || year < 1900) return null
    return Calendar.getInstance().apply {
        clear()
        set(year, month, day)
    }.timeInMillis
}
