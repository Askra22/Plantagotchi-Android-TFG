package es.upm.miw.tamamochi.domain.services.device

import es.upm.miw.tamamochi.domain.model.pojos.weather.ExternalWeather
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

interface IWeatherRESTAPIService {
    @GET("weather")
    fun getCurrentWeather(
        @Query("lat") lat: Double?,
        @Query("lon") lon: Double?,
        @Query("appid") appid: String?
    ): Call<ExternalWeather?>?
}
