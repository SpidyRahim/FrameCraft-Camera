package com.framecraft.app

import android.app.Application

class FrameCraftApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }

    override fun onTerminate() {
        container.feedbackUtils.release()
        super.onTerminate()
    }
}
