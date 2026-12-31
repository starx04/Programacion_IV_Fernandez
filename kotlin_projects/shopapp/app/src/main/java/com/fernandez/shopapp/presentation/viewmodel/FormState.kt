package com.fernandez.shopapp.presentation.viewmodel

/** Estado de guardado de los formularios de administración. */
sealed interface FormState {
    data object Idle : FormState
    data object Saving : FormState
    /** Guardado: la pantalla cierra el formulario y vuelve a [Idle]. */
    data object Saved : FormState
    data class Error(val message: String) : FormState
}
