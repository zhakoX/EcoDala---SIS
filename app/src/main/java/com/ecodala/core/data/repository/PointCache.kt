package com.ecodala.core.data.repository

import androidx.room.*
import com.ecodala.core.domain.model.RecyclingPoint
import com.ecodala.core.domain.model.WasteType
import kotlinx.coroutines.flow.Flow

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
) {
    fun toDomain() = RecyclingPoint(
        id, name, address, phone, openingHours, latitude, longitude, rating, distanceMeters,
        materials.split(",").filter(String::isNotEmpty).map(WasteType::valueOf), rewardPoints
    )
}

fun RecyclingPoint.toEntity() = PointEntity(
    id, name, address, phone, openingHours, latitude, longitude, rating, distanceMeters,
    acceptedWasteTypes.joinToString(",") { it.name }, rewardPoints
)

@Dao
abstract class PointDao {
    @Query("SELECT * FROM points ORDER BY rowid")
    abstract fun observe(): Flow<List<PointEntity>>

    @Query("DELETE FROM points")
    abstract suspend fun clear()

    @Insert
    abstract suspend fun insert(rows: List<PointEntity>)

    @Transaction
    open suspend fun replace(rows: List<PointEntity>) {
        clear()
        insert(rows)
    }
}

@Database(entities = [PointEntity::class], version = 1, exportSchema = false)
abstract class PointDatabase : RoomDatabase() {
    abstract fun points(): PointDao
}
