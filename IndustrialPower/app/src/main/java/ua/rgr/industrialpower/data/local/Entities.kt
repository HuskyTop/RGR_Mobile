package ua.rgr.industrialpower.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "energy_readings")
data class EnergyReading(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val power: Double,       // кВт
    val voltage: Double,     // В
    val current: Double,     // А
    val frequency: Double,   // Гц
    val powerFactor: Double  // cos φ
)

@Entity(tableName = "equipment")
data class Equipment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val powerKw: Double,
    val powerFactor: Double,
    val isOn: Boolean
)

@Entity(
    tableName = "alarm_events",
    foreignKeys = [ForeignKey(
        entity = EnergyReading::class,
        parentColumns = ["id"], childColumns = ["readingId"],
        onDelete = ForeignKey.SET_NULL
    )],
    indices = [Index("readingId")]
)
data class AlarmEvent(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val readingId: Long?,
    val timestamp: Long,
    val type: String,
    val description: String
)
