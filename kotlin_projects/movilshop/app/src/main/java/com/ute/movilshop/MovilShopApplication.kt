package com.ute.movilshop

import android.app.Application
import com.ute.movilshop.di.AppContainer

class MovilShopApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer()
    }
}
