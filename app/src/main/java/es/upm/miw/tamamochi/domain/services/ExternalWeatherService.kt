package es.upm.miw.tamamochi.domain.services

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Binder
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.lifecycle.LifecycleService
import es.upm.miw.tamamochi.domain.model.TamamochiViewModel
import es.upm.miw.tamamochi.domain.model.pojos.weather.ExternalWeather
import es.upm.miw.tamamochi.domain.services.device.IWeatherRESTAPIService
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ExternalWeatherService : LifecycleService(), LocationListener {
    private var tamamochiViewModel: TamamochiViewModel? = null
    private val mBinder: LocalBinder = LocalBinder()

    private var handler: Handler? = null
    private var locationManager: LocationManager? = null
    private var currentLocation: Location? = null

    private val weatherApi: IWeatherRESTAPIService by lazy {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val unitsInterceptor = Interceptor { chain ->
            val original = chain.request()
            val url = original.url.newBuilder()
                .addQueryParameter("units", "metric")
                .build()
            chain.proceed(original.newBuilder().url(url).build())
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor(unitsInterceptor)
            .build()

        Retrofit.Builder()
            .client(client)
            .baseUrl(API_BASE)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(IWeatherRESTAPIService::class.java)
    }

    private val runnableService: Runnable = object : Runnable {
        override fun run() {
            val lat = currentLocation?.latitude ?: 40.4168
            val lon = currentLocation?.longitude ?: -3.7038

            weatherApi.getCurrentWeather(lat, lon, API_KEY)
                ?.enqueue(object : Callback<ExternalWeather?> {
                    override fun onResponse(
                        call: Call<ExternalWeather?>,
                        response: Response<ExternalWeather?>
                    ) {
                        response.body()?.let { ew ->
                            tamamochiViewModel?.setExternalEvironment(ew)
                            Log.i(TAG, "Clima actualizado correctamente")
                        }
                    }

                    override fun onFailure(call: Call<ExternalWeather?>, t: Throwable) {
                        Log.e(TAG, "Error message: ${t.message}")
                    }
                })

            handler?.postDelayed(this, DEFAULT_SYNC_INTERVAL)
        }
    }

    override fun onLocationChanged(newLocation: Location) {
        this.currentLocation = newLocation
    }

    inner class LocalBinder : Binder() {
        val service: ExternalWeatherService
            get() = this@ExternalWeatherService
    }

    override fun onBind(intent: Intent): IBinder? {
        super.onBind(intent)
        return mBinder
    }

    override fun onCreate() {
        super.onCreate()
        tamamochiViewModel = TamamochiViewModel.getInstance()
        locationManager = getSystemService(LOCATION_SERVICE) as LocationManager

        val hasFineLocation = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarseLocation = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

        if (hasFineLocation || hasCoarseLocation) {
            locationManager?.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0L, 0.0f, this)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        handler = Handler(Looper.getMainLooper())
        handler?.post(runnableService)
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        handler?.removeCallbacks(runnableService)
    }

    companion object {
        const val TAG: String = "MiW - ExternalWeatherService"
        const val API_BASE: String = "https://api.openweathermap.org/data/2.5/"
        const val API_KEY: String = "64a11662c29d0a3f939279a12b94144c"
        const val DEFAULT_SYNC_INTERVAL: Long = 10 * 1000L
    }
}