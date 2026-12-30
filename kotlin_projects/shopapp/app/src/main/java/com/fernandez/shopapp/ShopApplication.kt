package com.fernandez.shopapp

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/** Punto de entrada de Hilt: genera el contenedor de dependencias de toda la app. */
@HiltAndroidApp
class ShopApplication : Application()
