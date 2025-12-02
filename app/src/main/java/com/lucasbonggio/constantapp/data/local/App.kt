package com.lucasbonggio.constantapp.data.local

import android.app.Application
import com.lucasbonggio.constantapp.util.Utils

class App : Application() {

    override fun onCreate() {
        super.onCreate()
        Utils.scheduleDailyReminder(this)
    }
}