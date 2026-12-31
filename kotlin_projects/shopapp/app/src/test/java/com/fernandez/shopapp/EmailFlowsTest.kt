package com.fernandez.shopapp

import com.fernandez.shopapp.domain.model.Recipient
import com.fernandez.shopapp.domain.model.ResetCode
import com.fernandez.shopapp.domain.model.parseRecipient
import com.fernandez.shopapp.domain.model.parseResetLink
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EmailFlowsTest {

    @Test
    fun parseResetLink_sacaUidYToken() {
        val expected = ResetCode("Mg", "abc-123")
        assertEquals(expected, parseResetLink("https://tienda.test/reset?uid=Mg&token=abc-123"))
        assertEquals(expected, parseResetLink("https://tienda.test/reset?token=abc-123&uid=Mg#inicio"))
    }

    @Test
    fun parseResetLink_textoSuelto_devuelveNull() {
        assertNull(parseResetLink("Mg"))
        assertNull(parseResetLink("https://tienda.test/reset?uid=Mg"))
    }

    @Test
    fun parseRecipient_unIdMalEscritoNuncaEsEnvioMasivo() {
        assertEquals(Recipient.Everyone, parseRecipient("  "))
        assertEquals(Recipient.One(2), parseRecipient(" 2 "))
        listOf("2a", "-1", "0", "1.5", "99999999999").forEach { assertNull(it, parseRecipient(it)) }
    }
}
