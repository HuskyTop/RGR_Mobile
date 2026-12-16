package ua.rgr.industrialpower.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ua.rgr.industrialpower.data.local.*
import ua.rgr.industrialpower.data.remote.EnergyApi
import ua.rgr.industrialpower.domain.AlarmDetector
import ua.rgr.industrialpower.domain.AlarmType
import ua.rgr.industrialpower.domain.PowerCalculator

interface EnergyRepository {
    val readings: Flow<List<EnergyReading>>
    val equipment: Flow<List<Equipment>>
    val alarms: Flow<List<AlarmEvent>>
    suspend fun seedIfEmpty()
    suspend fun poll(fault: Boolean)
    /** Повертає false, якщо вмикання перевищило б ліміт потужності. */
    suspend fun setEquipmentState(id: Long, isOn: Boolean): Boolean
    suspend fun clearAlarms()
    suspend fun hourlyProfile(): List<Double>
}

class EnergyRepositoryImpl(
    private val api: EnergyApi,
    private val readingDao: ReadingDao,
    private val equipmentDao: EquipmentDao,
    private val alarmDao: AlarmDao,
    private val clock: () -> Long = System::currentTimeMillis
) : EnergyRepository {
    private val mutex = Mutex()
    private var activeAlarms = emptySet<AlarmType>()

    override val readings = readingDao.observeLatest(60).map { it.reversed() }
    override val equipment = equipmentDao.observeAll()
    override val alarms = alarmDao.observeAll()

    override suspend fun seedIfEmpty(): Unit = mutex.withLock {
        if (equipmentDao.getAll().isEmpty()) equipmentDao.insertAll(
            listOf(
                Equipment(name = "Компресор К-1", powerKw = 75.0, powerFactor = 0.84, isOn = true),
                Equipment(name = "Насос Н-1", powerKw = 37.0, powerFactor = 0.86, isOn = true),
                Equipment(name = "Конвеєр КВ-1", powerKw = 22.0, powerFactor = 0.88, isOn = true),
                Equipment(name = "Вентиляція В-1", powerKw = 15.0, powerFactor = 0.90, isOn = true),
                Equipment(name = "Зварювальний пост", powerKw = 45.0, powerFactor = 0.60, isOn = false),
                Equipment(name = "Індукційна піч", powerKw = 110.0, powerFactor = 0.78, isOn = false)
            )
        )
    }

    override suspend fun poll(fault: Boolean) {
        val load = PowerCalculator.summarize(equipmentDao.getAll())
        val dto = api.getReading(load.activeKw, load.powerFactor, fault)
        val draft = EnergyReading(
            timestamp = clock(), power = dto.power, voltage = dto.voltage,
            current = dto.current, frequency = dto.frequency, powerFactor = dto.powerFactor
        )
        val id = readingDao.insert(draft)
        val detected = AlarmDetector.detect(draft)
        // У журнал потрапляє лише поява аварії, а не кожне опитування
        (detected - activeAlarms).forEach { type ->
            alarmDao.insert(AlarmEvent(
                readingId = id, timestamp = draft.timestamp, type = type.title,
                description = "U = %.0f В, f = %.2f Гц, P = %.1f кВт, cos φ = %.2f"
                    .format(draft.voltage, draft.frequency, draft.power, draft.powerFactor)
            ))
        }
        activeAlarms = detected
        if (id > 2000) readingDao.deleteUpTo(id - 2000)
    }

    override suspend fun setEquipmentState(id: Long, isOn: Boolean): Boolean = mutex.withLock {
        val updated = equipmentDao.getAll().map { if (it.id == id) it.copy(isOn = isOn) else it }
        if (isOn && PowerCalculator.summarize(updated).activeKw > AlarmDetector.POWER_LIMIT_KW) {
            return@withLock false
        }
        equipmentDao.setOn(id, isOn)
        true
    }

    override suspend fun clearAlarms() = alarmDao.clear()

    override suspend fun hourlyProfile() = api.getHistory().hourlyKw
}
