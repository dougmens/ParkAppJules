package com.parkmind.autofinder

import android.app.Application
import com.parkmind.autofinder.data.local.AppDatabase
import com.parkmind.autofinder.data.repo.ParkingRepository

class ParkMindApp : Application() {

    // Manual Dependency Injection
    lateinit var database: AppDatabase
    lateinit var parkingRepository: ParkingRepository

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.build(this)
        parkingRepository = ParkingRepository(database.parkingDao())
    }
}
