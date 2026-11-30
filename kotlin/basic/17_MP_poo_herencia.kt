open class Dispositivo(val marca: String) {
    fun mostrarMarca() {
        println("Dispositivo: $marca")
    }
}

class Smartphone(marca: String, val almacenamiento: Int) : Dispositivo(marca) {
    fun mostrarAlmacenamiento() {
        println("Almacenamiento: $almacenamiento GB")
    }
}

fun main() {
    val celular = Smartphone("Samsung Galaxy S24", 256)
    celular.mostrarMarca()
    celular.mostrarAlmacenamiento()
}