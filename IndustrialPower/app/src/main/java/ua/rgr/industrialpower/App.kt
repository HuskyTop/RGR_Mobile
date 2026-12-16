package ua.rgr.industrialpower

import android.app.Application
import androidx.room.Room
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import ua.rgr.industrialpower.data.local.AppDatabase
import ua.rgr.industrialpower.data.remote.EnergyApi
import ua.rgr.industrialpower.data.remote.MockServerInterceptor
import ua.rgr.industrialpower.data.repository.EnergyRepository
import ua.rgr.industrialpower.data.repository.EnergyRepositoryImpl

class App : Application() {
    val repository: EnergyRepository by lazy {
        val db = Room.databaseBuilder(this, AppDatabase::class.java, "industrial.db").build()
        val api = Retrofit.Builder()
            .baseUrl("http://mock.local/")
            .client(OkHttpClient.Builder().addInterceptor(MockServerInterceptor()).build())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(EnergyApi::class.java)
        EnergyRepositoryImpl(api, db.readingDao(), db.equipmentDao(), db.alarmDao())
    }
}
