package com.splitease

import android.app.Application
import com.splitease.data.local.AppDatabase
import com.splitease.data.remote.api.RetrofitClient

/**
 * Application class for SplitEase.
 * Initializes singletons for database and network client.
 */
class SplitEaseApp : Application() {

    lateinit var database: AppDatabase
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        database = AppDatabase.getInstance(this)
        RetrofitClient.init(this)
    }

    companion object {
        lateinit var instance: SplitEaseApp
            private set
    }
}
