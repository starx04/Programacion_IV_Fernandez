package com.fernandez.shopapp.presentation.viewmodel

/**
 * Validaciones del formulario antes de llamar al backend.
 * Devuelven un mapa campo -> mensaje; vacío significa que todo está bien.
 * Las claves coinciden con las que usa ShopAPI ("username", "email", "password", "password2"),
 * así la pantalla muestra igual un error local que uno del servidor.
 */
object AuthValidation {
    const val MIN_USERNAME = 3
    const val MIN_PASSWORD = 8

    fun validateLogin(username: String, password: String): Map<String, String> = buildMap {
        if (username.isBlank()) put("username", "Ingresa tu usuario")
        if (password.isEmpty()) put("password", "Ingresa tu contraseña")
    }

    fun validateRegister(
        username: String,
        email: String,
        password: String,
        password2: String,
    ): Map<String, String> = buildMap {
        if (username.trim().length < MIN_USERNAME) {
            put("username", "El usuario debe tener al menos $MIN_USERNAME caracteres")
        }
        if (!email.trim().contains('@')) put("email", "Ingresa un correo válido")
        if (password.length < MIN_PASSWORD) {
            put("password", "La contraseña debe tener al menos $MIN_PASSWORD caracteres")
        }
        if (password2 != password) put("password2", "Las contraseñas no coinciden")
    }
}
