package ua.rgr.industrialpower

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import ua.rgr.industrialpower.data.local.*

class FakeReadingDao : ReadingDao {
    val items = MutableStateFlow<List<EnergyReading>>(emptyList())
    override suspend fun insert(reading: EnergyReading): Long {
        val id = items.value.size + 1L
        items.value += reading.copy(id = id)
        return id
    }
    override fun observeLatest(limit: Int) = items.map { it.reversed().take(limit) }
    override suspend fun deleteUpTo(id: Long) { items.value = items.value.filter { it.id > id } }
}

class FakeEquipmentDao : EquipmentDao {
    val items = MutableStateFlow<List<Equipment>>(emptyList())
    override fun observeAll() = items
    override suspend fun getAll() = items.value
    override suspend fun insertAll(items: List<Equipment>) {
        this.items.value += items.mapIndexed { i, e -> e.copy(id = i + 1L) }
    }
    override suspend fun setOn(id: Long, isOn: Boolean) {
        items.value = items.value.map { if (it.id == id) it.copy(isOn = isOn) else it }
    }
}

class FakeAlarmDao : AlarmDao {
    val items = MutableStateFlow<List<AlarmEvent>>(emptyList())
    override suspend fun insert(event: AlarmEvent) { items.value += event }
    override fun observeAll() = items
    override suspend fun clear() { items.value = emptyList() }
}
