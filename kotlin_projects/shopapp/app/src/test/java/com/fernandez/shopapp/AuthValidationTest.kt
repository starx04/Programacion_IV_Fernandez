package com.fernandez.shopapp

import com.fernandez.shopapp.presentation.viewmodel.AuthValidation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthValidationTest {

    @Test
    fun login_camposVacios_marcaAmbos() {
        val errors = AuthValidation.validateLogin("  ", "")
        assertEquals(setOf("username", "password"), errors.keys)
    }

    @Test
    fun login_datosCompletos_sinErrores() {
        assertTrue(AuthValidation.validateLogin("antoni", "x").isEmpty())
    }

    @Test
    fun registro_valido_sinErrores() {
        val errors = AuthValidation.validateRegister("antoni", "a@ute.ec", "clave1234", "clave1234")
        assertTrue(errors.isEmpty())
    }

    @Test
    fun registro_reglasDelFormulario() {
        val errors = AuthValidation.validateRegister(" ab ", "sin-arroba", "corta", "otra")
        assertEquals(setOf("username", "email", "password", "password2"), errors.keys)
    }

    @Test
    fun registro_contrasenaDe8EsValida() {
        val errors = AuthValidation.validateRegister("abc", "a@b", "12345678", "12345678")
        assertTrue(errors.isEmpty())
    }
}
