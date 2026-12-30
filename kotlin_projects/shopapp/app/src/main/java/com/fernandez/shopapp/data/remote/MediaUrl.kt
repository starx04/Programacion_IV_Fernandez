package com.fernandez.shopapp.data.remote

import com.fernandez.shopapp.BuildConfig

/**
 * ShopAPI devuelve las imágenes como ruta relativa ("/media/products/x.jpg").
 * Coil necesita una URL absoluta, así que se arma con el origen del backend
 * (la base URL sin el sufijo "/api/"). Las URLs ya absolutas se dejan igual.
 */
fun resolveMediaUrl(path: String?, apiBaseUrl: String = BuildConfig.API_BASE_URL): String? {
    if (path.isNullOrBlank()) return null
    if (path.startsWith("http://") || path.startsWith("https://")) return path
    val origin = apiBaseUrl.trimEnd('/').removeSuffix("/api")
    return origin + if (path.startsWith("/")) path else "/$path"
}
