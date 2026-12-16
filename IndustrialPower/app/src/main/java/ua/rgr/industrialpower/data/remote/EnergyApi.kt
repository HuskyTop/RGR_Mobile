package ua.rgr.industrialpower.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

data class ReadingDto(
    val power: Double, val voltage: Double, val current: Double,
    val frequency: Double, val powerFactor: Double
)

data class HistoryDto(val hourlyKw: List<Double>)

interface EnergyApi {
    @GET("api/v1/reading")
    suspend fun getReading(
        @Query("p") activeKw: Double,
        @Query("pf") powerFactor: Double,
        @Query("fault") fault: Boolean
    ): ReadingDto

    @GET("api/v1/history")
    suspend fun getHistory(): HistoryDto
}
