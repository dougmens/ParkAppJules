package com.parkmind.autofinder.data.local

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "parking_events")
data class ParkingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val lat: Double,
    val lon: Double,
    val time: Long
)

@Dao
interface ParkingDao {
    @Query("SELECT * FROM parking_events ORDER BY time DESC LIMIT 1")
    fun getLastParking(): Flow<ParkingEntity?>

    @Query("SELECT * FROM parking_events ORDER BY time DESC")
    fun getAllHistory(): Flow<List<ParkingEntity>>

    @Insert
    suspend fun insert(event: ParkingEntity)
}

@Database(entities = [ParkingEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun parkingDao(): ParkingDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun build(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "parkmind.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
