package ua.rgr.industrialpower.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ReadingDao {
    @Insert
    suspend fun insert(reading: EnergyReading): Long

    @Query("SELECT * FROM energy_readings ORDER BY id DESC LIMIT :limit")
    fun observeLatest(limit: Int): Flow<List<EnergyReading>>

    @Query("DELETE FROM energy_readings WHERE id <= :id")
    suspend fun deleteUpTo(id: Long)
}

@Dao
interface EquipmentDao {
    @Query("SELECT * FROM equipment ORDER BY id")
    fun observeAll(): Flow<List<Equipment>>

    @Query("SELECT * FROM equipment ORDER BY id")
    suspend fun getAll(): List<Equipment>

    @Insert
    suspend fun insertAll(items: List<Equipment>)

    @Query("UPDATE equipment SET isOn = :isOn WHERE id = :id")
    suspend fun setOn(id: Long, isOn: Boolean)
}

@Dao
interface AlarmDao {
    @Insert
    suspend fun insert(event: AlarmEvent)

    @Query("SELECT * FROM alarm_events ORDER BY id DESC")
    fun observeAll(): Flow<List<AlarmEvent>>

    @Query("DELETE FROM alarm_events")
    suspend fun clear()
}
