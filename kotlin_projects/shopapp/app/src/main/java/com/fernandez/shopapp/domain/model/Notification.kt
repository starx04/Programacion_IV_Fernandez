package com.fernandez.shopapp.domain.model

const val MAX_SUBJECT_LENGTH = 200

data class NotificationResult(val sent: Int, val failed: Int)

sealed interface Recipient {
    data object Everyone : Recipient
    data class One(val userId: Int) : Recipient
}

/** Vacío = todos. Un ID mal escrito devuelve null: nunca debe terminar en un envío masivo. */
fun parseRecipient(text: String): Recipient? {
    val value = text.trim()
    if (value.isEmpty()) return Recipient.Everyone
    return value.toIntOrNull()?.takeIf { it > 0 }?.let(Recipient::One)
}
