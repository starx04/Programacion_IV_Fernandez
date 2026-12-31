package com.fernandez.shopapp

import com.fernandez.shopapp.domain.model.isValidSlug
import com.fernandez.shopapp.domain.model.toSlug
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SlugTest {

    @Test
    fun toSlug_quitaTildesSimbolosYEspacios() {
        assertEquals("electronica-y-ninos", "  Electrónica y  Niños! ".toSlug())
        assertEquals("audio-video", "Audio - Vídeo".toSlug())
        assertEquals("", "¡¿?!".toSlug())
    }

    @Test
    fun isValidSlug_soloMinusculasNumerosYGuiones() {
        assertTrue(isValidSlug("audio-2026"))
        assertFalse(isValidSlug("Audio"))
        assertFalse(isValidSlug("audio video"))
        assertFalse(isValidSlug(""))
    }
}
