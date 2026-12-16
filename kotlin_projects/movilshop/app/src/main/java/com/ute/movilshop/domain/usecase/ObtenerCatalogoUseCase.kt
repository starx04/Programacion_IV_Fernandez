package com.ute.movilshop.domain.usecase

import com.ute.movilshop.domain.model.Smartphone
import com.ute.movilshop.domain.repository.SmartphoneRepository

/** Devuelve solo los equipos con stock, opcionalmente filtrados por marca. */
class ObtenerCatalogoUseCase(private val repositorio: SmartphoneRepository) {
    operator fun invoke(marcaId: Int? = null): List<Smartphone> =
        repositorio.obtenerCatalogo()
            .filter { repositorio.obtenerInventario(it.id)?.disponible == true }
            .filter { marcaId == null || it.marca.id == marcaId }
            .sortedBy { it.precioCentavos }
}
