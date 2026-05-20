package com.meshmessenger.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

/**
 * Application class for MeshMessenger
 * Initializes Hilt dependency injection and Timber logging
 */
@HiltAndroidApp
class MeshMessengerApp : Application() {

    override fun onCreate() {
        super.onCreate()
        
        // Initialize Timber for logging
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        } else {
            // TODO: Add crash reporting tree (Firebase Crashlytics, Sentry, etc.)
            // Timber.plant(CrashReportingTree())
        }
        
        Timber.d("MeshMessenger application started")
        
        // Initialize SQLCipher (if using encrypted database)
        // net.sqlcipher.database.SQLiteDatabase.loadLibs(this)
    }
}
