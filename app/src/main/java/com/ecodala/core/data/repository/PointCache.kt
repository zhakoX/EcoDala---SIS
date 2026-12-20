package com.ecodala.core.data.repository

import androidx.room.*

@Entity(tableName = "points")
data class PointEntity(
    @PrimaryKey val id: String,
    val name: String,
    val address: String,
    val phone: String,
    val openingHours: String,
    val latitude: Double,
    val longitude: Double,
    val rating: Double,
    val distanceMeters: Int,
    val materials: String,
    val rewardPoints: Int
)

@Entity(tableName = "map_cache")
data class MapCache(@PrimaryKey val query: String, val received: Long, val json: String)

val mapMigration = object : androidx.room.migration.Migration(1, 2) {
    override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS map_cache (query TEXT NOT NULL PRIMARY KEY, received INTEGER NOT NULL, json TEXT NOT NULL)")
    }
}

@Dao
abstract class PointDao {
    @Query("SELECT * FROM map_cache WHERE query = :key")
    abstract suspend fun cached(key: String): MapCache?

    @Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    abstract suspend fun save(row: MapCache)
}

@Database(entities = [PointEntity::class, MapCache::class], version = 2, exportSchema = false)
abstract class PointDatabase : RoomDatabase() {
    abstract fun points(): PointDao
}
