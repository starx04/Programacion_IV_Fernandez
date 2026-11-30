class Celular {
    var modelo = ""
    var bateria = 0
}

class Cargador(var tipo: String, var amperaje: Int = 0) {

    fun cargar() {
        println("Cargando equipo móvil en tienda")
    }

    fun FernandezPuedeCargar(voltaje: Int = 0) {
        var potencia: Int = voltaje * amperaje
        if (potencia >= 0) {
            println("Cargador $tipo tiene potencia para cargar el equipo")
        } else {
            println("Cargador $tipo no tiene la potencia para cargar el equipo")
        }
    }
}

fun main() {
    val celular1 = Celular()
    celular1.modelo = "iPhone 15"
    val celular2 = Celular()
    celular2.modelo = "Samsung S24"
    celular2.bateria = 60

    println("${celular1.modelo}:${celular1.bateria}%")
    println("${celular2.modelo}:${celular2.bateria}%")

    val cargador1 = Cargador("Tipo C", 5)
    val cargador2 = Cargador("Carga Rápida", 51)
    println("${cargador1.tipo}")
    cargador1.cargar()
    println("${cargador2.tipo}")
    cargador2.cargar()
    cargador1.FernandezPuedeCargar(4)
    cargador2.FernandezPuedeCargar(-5)
}