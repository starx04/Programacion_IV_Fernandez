package com.ute.movilstore.utils

/**
 * Validación de IMEI (15 dígitos) con el algoritmo de Luhn.
 * El último dígito es de control: se calcula a partir de los 14 anteriores.
 */
object ValidadorImei {

    fun limpiar(entrada: String): String = entrada.filter { it.isDigit() }.take(15)

    fun esValido(imei: String): Boolean {
        if (imei.length != 15 || !imei.all { it.isDigit() }) return false
        val suma = imei.mapIndexed { i, c ->
            val d = c.digitToInt()
            if (i % 2 == 1) (d * 2).let { if (it > 9) it - 9 else it } else d
        }.sum()
        return suma % 10 == 0
    }

    fun mensaje(imei: String): String? = when {
        imei.isEmpty()      -> null
        imei.length < 15    -> "Faltan ${15 - imei.length} dígito(s)"
        !esValido(imei)     -> "IMEI inválido: dígito de control incorrecto"
        else                -> null
    }
}
