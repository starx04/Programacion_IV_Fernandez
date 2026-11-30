abstract class Dispositivo {
    abstract fun activar()
}

class TelefonoPlegable : Dispositivo() {
    override fun activar() {
        println("Desplegando pantalla principal y activando red 5G")
    }
}

class Smartwatch : Dispositivo() {
    override fun activar() {
        println("Vinculando reloj inteligente con el equipo móvil")
    }
}

fun main() {
    val telefono = TelefonoPlegable()
    telefono.activar()
    val reloj = Smartwatch()
    reloj.activar()
}