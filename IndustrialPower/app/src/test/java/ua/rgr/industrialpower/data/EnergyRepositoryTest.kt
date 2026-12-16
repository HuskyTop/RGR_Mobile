package ua.rgr.industrialpower.data

import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import ua.rgr.industrialpower.*
import ua.rgr.industrialpower.data.remote.EnergyApi
import ua.rgr.industrialpower.data.remote.MockServerInterceptor
import ua.rgr.industrialpower.data.repository.EnergyRepositoryImpl
import kotlin.random.Random

/** Інтеграційні тести: Repository + Retrofit + mock-сервер. */
class EnergyRepositoryTest {
    private val readings = FakeReadingDao()
    private val equipment = FakeEquipmentDao()
    private val alarms = FakeAlarmDao()
    private lateinit var repo: EnergyRepositoryImpl

    @Before fun setUp() {
        val api = Retrofit.Builder().baseUrl("http://mock.local/")
            .client(OkHttpClient.Builder().addInterceptor(MockServerInterceptor(Random(42))).build())
            .addConverterFactory(GsonConverterFactory.create())
            .build().create(EnergyApi::class.java)
        repo = EnergyRepositoryImpl(api, readings, equipment, alarms) { 1000L }
    }

    @Test fun `seed is idempotent`() = runTest {
        repo.seedIfEmpty(); repo.seedIfEmpty()
        assertEquals(6, equipment.items.value.size)
    }

    @Test fun `poll saves a reading`() = runTest {
        repo.seedIfEmpty(); repo.poll(false)
        assertEquals(1, readings.items.value.size)
    }

    @Test fun `continuous fault is logged once`() = runTest {
        repo.seedIfEmpty(); repo.poll(true)
        val count = alarms.items.value.count { it.type == "Знижена напруга" }
        repo.poll(true)
        assertEquals(1, count)
        assertEquals(1, alarms.items.value.count { it.type == "Знижена напруга" })
    }

    @Test fun `power limit blocks switching on`() = runTest {
        repo.seedIfEmpty()
        assertTrue(repo.setEquipmentState(5, true))   // 149 + 45 = 194 кВт
        assertFalse(repo.setEquipmentState(6, true))  // 194 + 110 > 250 кВт
    }

    @Test fun `history contains 24 hours`() = runTest {
        assertEquals(24, repo.hourlyProfile().size)
    }
}
