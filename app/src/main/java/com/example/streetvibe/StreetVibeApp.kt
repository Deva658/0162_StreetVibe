package com.example.streetvibe

import android.app.Application
import com.example.streetvibe.repositori.ContainerApp
import com.example.streetvibe.repositori.DefaultContainerApp

class StreetVibeApp : Application() {
    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        container = DefaultContainerApp(this)
    }
}