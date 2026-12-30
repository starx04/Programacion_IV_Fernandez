package com.ute.movilshop.data.local

import com.ute.movilshop.domain.model.Condicion
import com.ute.movilshop.domain.model.Especificaciones
import com.ute.movilshop.domain.model.Inventario
import com.ute.movilshop.domain.model.Marca
import com.ute.movilshop.domain.model.Rol
import com.ute.movilshop.domain.model.SistemaOperativo
import com.ute.movilshop.domain.model.Smartphone
import com.ute.movilshop.domain.model.Usuario

/** Datos en memoria para el checkpoint 01. En checkpoints siguientes se reemplazan por Room / API. */
object DatosDePrueba {

    val samsung = Marca(1, "Samsung", "Corea del Sur")
    val apple   = Marca(2, "Apple", "Estados Unidos")
    val xiaomi  = Marca(3, "Xiaomi", "China")
    val motorola = Marca(4, "Motorola", "Estados Unidos")

    val marcas = listOf(samsung, apple, xiaomi, motorola)

    val smartphones = listOf(
        Smartphone(1, samsung, "Galaxy A55",
            Especificaciones(6.6, 8, 256, 50, 5000, SistemaOperativo.ANDROID, true), 449_00),
        Smartphone(2, samsung, "Galaxy S24",
            Especificaciones(6.2, 8, 256, 50, 4000, SistemaOperativo.ANDROID, true), 899_00),
        Smartphone(3, apple, "iPhone 15",
            Especificaciones(6.1, 6, 128, 48, 3349, SistemaOperativo.IOS, true), 999_00),
        Smartphone(4, apple, "iPhone 13",
            Especificaciones(6.1, 4, 128, 12, 3240, SistemaOperativo.IOS, true), 549_00, Condicion.REACONDICIONADO),
        Smartphone(5, xiaomi, "Redmi Note 13",
            Especificaciones(6.67, 8, 256, 108, 5000, SistemaOperativo.ANDROID, false), 259_00),
        Smartphone(6, motorola, "Moto G84",
            Especificaciones(6.55, 12, 256, 50, 5000, SistemaOperativo.ANDROID, true), 299_00)
    )

    val inventario = listOf(
        Inventario(1, stock = 12),
        Inventario(2, stock = 4),
        Inventario(3, stock = 2),
        Inventario(4, stock = 1),
        Inventario(5, stock = 20),
        Inventario(6, stock = 0)
    )

    val usuarioDemo = Usuario(1, "Cliente Demo", "cliente@movilshop.ec", Rol.CLIENTE)
}
