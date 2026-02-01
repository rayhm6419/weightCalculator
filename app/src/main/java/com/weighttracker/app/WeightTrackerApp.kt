package com.weighttracker.app

import android.app.Application
import com.weighttracker.app.data.WeightRepository

class WeightTrackerApp : Application() {

    lateinit var weightRepository: WeightRepository
        private set

    override fun onCreate() {
        super.onCreate()
        weightRepository = WeightRepository(this)
    }
}
