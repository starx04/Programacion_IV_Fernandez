class CelularEncapsulamiento {
    private var stock = 100

    fun ingresarStock(cantidad: Int) {
        if (cantidad > 0) {
            stock += cantidad
        } else {
            println("Cantidad no valida")
        }
    }

    fun mostrarStock() {
        println("Stock disponible:$stock")
    }

    fun asignarStock(cantidad: Int) {
        stock = cantidad
    }
}

fun main() {
    val celular1 = CelularEncapsulamiento()
    celular1.ingresarStock(50)
    celular1.mostrarStock()
    celular1.asignarStock(30)
    celular1.mostrarStock()
}