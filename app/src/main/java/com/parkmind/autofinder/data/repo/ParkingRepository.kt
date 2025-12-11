package com.parkmind.autofinder.data.repo

import com.parkmind.autofinder.data.local.ParkingDao
import com.parkmind.autofinder.data.local.ParkingEntity
import com.parkmind.autofinder.domain.model.CarParkEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ParkingRepository(private val dao: ParkingDao) {

    val lastParking: Flow<CarParkEvent?> = dao.getLastParking().map { entity ->
        entity?.let { CarParkEvent(it.id, it.lat, it.lon, it.time) }
    }

    val history: Flow<List<CarParkEvent>> = dao.getAllHistory().map { list ->
        list.map { CarParkEvent(it.id, it.lat, it.lon, it.time) }
    }

    suspend fun saveParking(lat: Double, lon: Double) {
        dao.insert(ParkingEntity(lat = lat, lon = lon, time = System.currentTimeMillis()))
    }
}
