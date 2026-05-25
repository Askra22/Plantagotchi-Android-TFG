package es.upm.miw.tamamochi.domain.services.device

import es.upm.miw.tamamochi.domain.model.pojos.measurements.ActuatorCommand
import es.upm.miw.tamamochi.domain.model.pojos.measurements.AuthorizationBearer
import es.upm.miw.tamamochi.domain.model.pojos.measurements.Credentials
import es.upm.miw.tamamochi.domain.model.pojos.measurements.Measurement
import es.upm.miw.tamamochi.domain.model.pojos.measurements.Sensors
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ISpikeRESTAPIService {

    @POST("login")
    fun postAuthorizationBearer(
        @Body credentials: Credentials?
    ): Call<AuthorizationBearer?>?

    @GET("{deviceid}")
    fun getLastTelemetry(
        @Path("deviceid") deviceId: String?
    ): Call<Map<String, Measurement>?>?

    @POST("{deviceid}/actuators")
    fun sendActuatorCommand(
        @Path("deviceid") deviceId: String?,
        @Body command: ActuatorCommand
    ): Call<Any>?

    @GET("{deviceid}/values/timeseries")
    fun getTelemetries(
        @Header("Authorization") authorization: String?,
        @Path("deviceid") deviceId: String?,
        @Query("keys") keys: String?,
        @Query("startTs") startTs: String?,
        @Query("endTs") endTs: String?
    ): Call<Sensors?>?
}