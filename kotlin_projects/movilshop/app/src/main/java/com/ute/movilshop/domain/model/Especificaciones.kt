package com.ute.movilshop.domain.model

/** Ficha técnica de un smartphone. */
data class Especificaciones(
    val pantallaPulgadas: Double,
    val ramGb: Int,
    val almacenamientoGb: Int,
    val camaraPrincipalMp: Int,
    val bateriaMah: Int,
    val sistemaOperativo: SistemaOperativo,
    val tiene5G: Boolean
) {
    val resumen: String
        get() = "$ramGb GB RAM · $almacenamientoGb GB · ${pantallaPulgadas}\" · ${bateriaMah} mAh"
}

enum class SistemaOperativo { ANDROID, IOS }
