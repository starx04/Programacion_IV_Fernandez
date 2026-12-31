package com.fernandez.shopapp

import com.fernandez.shopapp.data.repository.toPart
import com.fernandez.shopapp.domain.model.ImageFile
import com.fernandez.shopapp.domain.model.MAX_IMAGE_BYTES
import com.fernandez.shopapp.domain.model.canUploadAsIs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ImageUploadTest {

    @Test
    fun canUploadAsIs_soloJpegOPngDentroDelLimite() {
        assertTrue(canUploadAsIs("image/jpeg", MAX_IMAGE_BYTES))
        assertTrue(canUploadAsIs("image/png", 10))
        assertFalse(canUploadAsIs("image/jpeg", MAX_IMAGE_BYTES + 1))
        assertFalse(canUploadAsIs("image/webp", 10))
        assertFalse(canUploadAsIs(null, 10))
    }

    @Test
    fun toPart_usaElCampoYElTipoQueEsperaElBackend() {
        val part = ImageFile(byteArrayOf(1, 2, 3), "image/png").toPart("avatar")
        assertEquals("form-data; name=\"avatar\"; filename=\"imagen.png\"", part.headers?.get("Content-Disposition"))
        assertEquals("image/png", part.body.contentType().toString())
        assertEquals(3L, part.body.contentLength())
    }
}
