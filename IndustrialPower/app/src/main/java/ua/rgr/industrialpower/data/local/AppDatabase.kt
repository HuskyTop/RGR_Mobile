package ua.rgr.industrialpower.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [EnergyReading::class, Equipment::class, AlarmEvent::class],
    version = 1, exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun readingDao(): ReadingDao
    abstract fun equipmentDao(): EquipmentDao
    abstract fun alarmDao(): AlarmDao
}
