package com.example.siiot_android

import android.app.Application

class GlobalApplication : Application(){
    private var instance : GlobalApplication? = null
    override fun onTerminate() {
        super.onTerminate()
        instance = null
    }
    override fun onCreate() {
        super.onCreate()
        instance = this
    }
}