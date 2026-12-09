package com.example.ucp2pam_0180.utils

import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.Period
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val localeId: Locale = Locale.forLanguageTag("id-ID")

/** 25000000 -> "Rp25.000.000" */
fun formatRupiah(nilai: Long): String {
    val format = NumberFormat.getCurrencyInstance(localeId)
    format.maximumFractionDigits = 0
    return format.format(nilai)
}

/** "2024-01-10" -> "10 Januari 2024" */
fun formatTanggal(tanggal: String?): String {
    if (tanggal.isNullOrBlank()) return "-"
    return try {
        LocalDate.parse(tanggal.take(10)).format(DateTimeFormatter.ofPattern("d MMMM yyyy", localeId))
    } catch (e: Exception) {
        tanggal
    }
}

/** "2024-01-10" -> "1 tahun 2 bulan" */
fun hitungUmur(tanggal: String?): String {
    if (tanggal.isNullOrBlank()) return "-"
    return try {
        val umur = Period.between(LocalDate.parse(tanggal.take(10)), LocalDate.now())
        when {
            umur.years > 0 && umur.months > 0 -> "${umur.years} tahun ${umur.months} bulan"
            umur.years > 0 -> "${umur.years} tahun"
            umur.months > 0 -> "${umur.months} bulan"
            else -> "${umur.days} hari"
        }
    } catch (e: Exception) {
        "-"
    }
}

/** Millis dari DatePicker (UTC) -> "yyyy-MM-dd" */
fun millisToDate(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toString()

/** "yyyy-MM-dd" -> millis UTC untuk DatePicker */
fun dateToMillis(tanggal: String): Long? = try {
    LocalDate.parse(tanggal.take(10)).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
} catch (e: Exception) {
    null
}
