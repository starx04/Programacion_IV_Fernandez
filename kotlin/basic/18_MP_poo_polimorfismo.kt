open class EquipoMovil {
    open fun mostrarGarantia() {
        println("Garantía estándar de 1 año en tienda")
    }
}

class CelularGamaAlta : EquipoMovil() {
    override fun mostrarGarantia() {
        println("Garantía extendida de 2 años y seguro contra accidentes")
    }
}

class CelularEconomico : EquipoMovil() {
    override fun mostrarGarantia() {
        println("Garantía básica de 6 meses por defectos de fábrica")
    }
}

fun main() {
    val equipo1 = CelularGamaAlta()
    val equipo2 = CelularEconomico()
    equipo1.mostrarGarantia()
    equipo2.mostrarGarantia()
}