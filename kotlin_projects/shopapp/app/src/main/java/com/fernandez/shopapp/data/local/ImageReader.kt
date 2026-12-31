package com.fernandez.shopapp.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresApi
import com.fernandez.shopapp.domain.model.ImageFile
import com.fernandez.shopapp.domain.model.canUploadAsIs
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.IOException
import javax.inject.Inject

private const val MAX_SIDE_PX = 1600
private const val JPEG_QUALITY = 85

/** Lee la foto elegida en la galería y, si hace falta, la reduce para cumplir el límite del backend. */
class ImageReader @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    suspend fun read(uri: Uri): Result<ImageFile> = withContext(Dispatchers.IO) {
        try {
            val mimeType = context.contentResolver.getType(uri)
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            when {
                bytes == null -> failure("No se pudo leer la imagen")
                canUploadAsIs(mimeType, bytes.size) -> Result.success(ImageFile(bytes, mimeType ?: "image/jpeg"))
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.P -> Result.success(shrink(uri))
                else -> failure("Elige una imagen JPEG o PNG de hasta 2 MB")
            }
        } catch (e: IOException) {
            failure("El archivo no es una imagen válida")
        } catch (e: SecurityException) {
            failure("No hay permiso para leer esa imagen")
        }
    }

    /** ImageDecoder respeta la orientación de la cámara, así que la foto no sale girada. */
    @RequiresApi(Build.VERSION_CODES.P)
    private fun shrink(uri: Uri): ImageFile {
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        val bitmap = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val longest = maxOf(info.size.width, info.size.height)
            if (longest > MAX_SIDE_PX) {
                val scale = MAX_SIDE_PX.toFloat() / longest
                decoder.setTargetSize(
                    (info.size.width * scale).toInt().coerceAtLeast(1),
                    (info.size.height * scale).toInt().coerceAtLeast(1),
                )
            }
        }
        val output = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)
        return ImageFile(output.toByteArray(), "image/jpeg")
    }

    private fun failure(message: String): Result<ImageFile> = Result.failure(IOException(message))
}
