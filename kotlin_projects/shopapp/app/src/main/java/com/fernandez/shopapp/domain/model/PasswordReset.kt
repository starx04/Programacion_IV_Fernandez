package com.fernandez.shopapp.domain.model

/** Datos que llegan en el correo de recuperación. */
data class ResetCode(val uid: String, val token: String)

/**
 * Saca uid y token del enlace del correo (…?uid=Mg&token=abc-123), para poder pegarlo completo
 * en lugar de copiar cada parte. Devuelve null si el texto no es un enlace de recuperación.
 */
fun parseResetLink(text: String): ResetCode? {
    fun param(name: String) = Regex("[?&]$name=([^&#\\s]+)").find(text)?.groupValues?.get(1)
    return ResetCode(uid = param("uid") ?: return null, token = param("token") ?: return null)
}
