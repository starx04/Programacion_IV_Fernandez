package com.ute.movilstore.ui.ajustes

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ute.movilstore.utils.PreferenciasRepository
import kotlinx.coroutines.launch

class AjustesViewModel_mp(
    private val repositorio: PreferenciasRepository
) : ViewModel() {

    val modoOscuro by lazy { repositorio.modoOscuro }
    val nombreSucursal by lazy { repositorio.nombreSucursal }
    val areaInventario by lazy { repositorio.areaInventario }
    val tamanioFuente by lazy { repositorio.tamanioFuente }

    fun toggleModoOscuro(activo: Boolean) {
        viewModelScope.launch { repositorio.setModoOscuro(activo) }
    }

    fun actualizarNombreSucursal(nombre: String) {
        viewModelScope.launch { repositorio.setNombreSucursal(nombre) }
    }

    fun actualizarAreaInventario(area: String) {
        viewModelScope.launch { repositorio.setAreaInventario(area) }
    }

    fun actualizarFuente(tamano: Int) {
        viewModelScope.launch { repositorio.setTamanioFuente(tamano) }
    }

    fun cerrarSesion() {
        viewModelScope.launch { repositorio.cerrarSesion() }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                AjustesViewModel_mp(PreferenciasRepository(context)) as T
        }
    }
}