package com.fernandez.shopapp.domain.model

/** Límite del backend para fotos de producto y avatares. */
const val MAX_IMAGE_BYTES = 2 * 1024 * 1024

private val supportedImageTypes = setOf("image/jpeg", "image/png")

/** Imagen lista para subir. */
class ImageFile(val bytes: ByteArray, val mimeType: String) {
    val fileName: String get() = if (mimeType == "image/png") "imagen.png" else "imagen.jpg"
}

/** El backend solo acepta JPEG o PNG de hasta 2 MB; lo demás hay que convertirlo antes. */
fun canUploadAsIs(mimeType: String?, sizeBytes: Int): Boolean =
    mimeType in supportedImageTypes && sizeBytes <= MAX_IMAGE_BYTES
