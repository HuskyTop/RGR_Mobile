package ua.rgr.industrialpower.data.remote

import com.google.gson.Gson
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import ua.rgr.industrialpower.domain.PowerCalculator
import kotlin.random.Random

/** Імітує REST-сервер лічильника електроенергії, тому реальне обладнання не потрібне. */
class MockServerInterceptor(private val random: Random = Random.Default) : Interceptor {
    private val gson = Gson()

    override fun intercept(chain: Interceptor.Chain): Response {
        val url = chain.request().url
        val body: Any? = when (url.encodedPath) {
            "/api/v1/reading" -> reading(
                url.queryParameter("p")!!.toDouble(),
                url.queryParameter("pf")!!.toDouble(),
                url.queryParameter("fault").toBoolean()
            )
            "/api/v1/history" -> history()
            else -> null
        }
        return Response.Builder()
            .request(chain.request())
            .protocol(Protocol.HTTP_1_1)
            .code(if (body == null) 404 else 200)
            .message(if (body == null) "Not Found" else "OK")
            .body(gson.toJson(body).toResponseBody("application/json".toMediaType()))
            .build()
    }

    private fun reading(load: Double, basePf: Double, fault: Boolean): ReadingDto {
        val power = load * random.nextDouble(0.96, 1.04)
        val voltage = if (fault) random.nextDouble(330.0, 350.0) else random.nextDouble(392.0, 408.0)
        val frequency = if (fault) random.nextDouble(49.4, 49.7) else random.nextDouble(49.93, 50.07)
        val pf = basePf.coerceIn(0.1, 1.0)
        return ReadingDto(power, voltage, PowerCalculator.lineCurrent(power, voltage, pf), frequency, pf)
    }

    /** Типовий добовий графік двозмінного підприємства. */
    private fun history() = HistoryDto(List(24) { hour ->
        val base = when (hour) {
            in 0..5 -> 45.0
            6, 7 -> 110.0
            in 8..11 -> 205.0
            12 -> 140.0
            in 13..17 -> 195.0
            in 18..21 -> 150.0
            else -> 70.0
        }
        base * random.nextDouble(0.9, 1.1)
    })
}
