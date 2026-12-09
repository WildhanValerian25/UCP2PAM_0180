package com.example.ucp2pam_0180

import android.app.Application
import com.example.ucp2pam_0180.di.AppContainer
import com.example.ucp2pam_0180.di.DefaultAppContainer

class TernakApp : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
