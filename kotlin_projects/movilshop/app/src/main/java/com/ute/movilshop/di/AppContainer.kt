package com.ute.movilshop.di

import com.ute.movilshop.data.repository.OrdenRepositoryImpl
import com.ute.movilshop.data.repository.SmartphoneRepositoryImpl
import com.ute.movilshop.domain.repository.OrdenRepository
import com.ute.movilshop.domain.repository.SmartphoneRepository
import com.ute.movilshop.domain.usecase.AgregarAlCarritoUseCase
import com.ute.movilshop.domain.usecase.CrearOrdenUseCase
import com.ute.movilshop.domain.usecase.ObtenerCatalogoUseCase

/** Inyección de dependencias manual: un solo lugar donde se conectan data y domain. */
class AppContainer {
    val smartphoneRepository: SmartphoneRepository = SmartphoneRepositoryImpl()
    val ordenRepository: OrdenRepository = OrdenRepositoryImpl()

    val obtenerCatalogo = ObtenerCatalogoUseCase(smartphoneRepository)
    val agregarAlCarrito = AgregarAlCarritoUseCase(smartphoneRepository)
    val crearOrden = CrearOrdenUseCase(smartphoneRepository, ordenRepository)
}
