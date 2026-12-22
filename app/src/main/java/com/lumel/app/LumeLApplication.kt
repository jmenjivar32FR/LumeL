package com.lumel.app

import android.app.Application
import com.lumel.app.data.AppContainer

class LumeLApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}