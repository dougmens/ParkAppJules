package com.parkmind.autofinder.data.local

import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "parking_events", indices = [Index(value = ["time"], name = "index_parking_events_time")])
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

@Database(entities = [ParkingEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun parkingDao(): ParkingDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE INDEX IF NOT EXISTS index_parking_events_time ON parking_events(time)")
            }
        }

        fun build(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "parkmind.db"
                )
                .addMigrations(MIGRATION_1_2)
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
