package com.fernandez.shopapp.presentation.components

import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

private val spanish = Locale.forLanguageTag("es")
private val dateFormat = DateTimeFormatter.ofPattern("dd MMM yyyy", spanish)
private val dateTimeFormat = DateTimeFormatter.ofPattern("dd MMM yyyy · HH:mm", spanish)

/** Fecha ISO del backend (en UTC) a texto en la zona horaria del celular. */
fun formatDate(iso: String, withTime: Boolean = false, zone: ZoneId = ZoneId.systemDefault()): String = try {
    OffsetDateTime.parse(iso).atZoneSameInstant(zone).format(if (withTime) dateTimeFormat else dateFormat)
} catch (e: DateTimeParseException) {
    iso.take(10)
}
