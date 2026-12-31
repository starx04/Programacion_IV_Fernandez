package com.fernandez.shopapp.data.repository

import com.fernandez.shopapp.domain.model.ImageFile
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

/** Parte multipart con el nombre de campo que espera ShopAPI ("image" o "avatar"). */
internal fun ImageFile.toPart(field: String): MultipartBody.Part =
    MultipartBody.Part.createFormData(field, fileName, bytes.toRequestBody(mimeType.toMediaType()))
