package es.upm.miw.tamamochi.domain.services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.os.Binder
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.lifecycle.LifecycleService
import es.upm.miw.tamamochi.R
import es.upm.miw.tamamochi.domain.model.Character
import es.upm.miw.tamamochi.domain.model.CharacterAge
import es.upm.miw.tamamochi.domain.model.CharacterStatus
import es.upm.miw.tamamochi.domain.model.TamamochiViewModel
import es.upm.miw.tamamochi.domain.model.pojos.measurements.AuthorizationBearer
import es.upm.miw.tamamochi.domain.model.pojos.measurements.Credentials
import es.upm.miw.tamamochi.domain.model.pojos.measurements.Measurement
import es.upm.miw.tamamochi.domain.repositories.CharacterRepository
import es.upm.miw.tamamochi.domain.services.device.ISpikeRESTAPIService
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class TamamochiPollingService : LifecycleService() {
    private var tamamochiViewModel: TamamochiViewModel? = null
    private var character: Character? = null
    private val mBinder: LocalBinder = LocalBinder()
    private var token: String? = null
    private var handler: Handler? = null

    private val httpClient: OkHttpClient by lazy {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val authInterceptor = okhttp3.Interceptor { chain ->
            val originalRequest = chain.request()
            val requestBuilder = originalRequest.newBuilder()
            token?.let {
                requestBuilder.header("Authorization", it)
            }

            chain.proceed(requestBuilder.build())
        }

        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor(authInterceptor) // Añadimos el inyector del token
            .build()
    }

    private val authApi: ISpikeRESTAPIService by lazy {
        Retrofit.Builder()
            .client(httpClient)
            .baseUrl(API_LOGIN_POST)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ISpikeRESTAPIService::class.java)
    }

    private val telemetryApi: ISpikeRESTAPIService by lazy {
        Retrofit.Builder()
            .client(httpClient)
            .baseUrl(API_BASE_GET)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ISpikeRESTAPIService::class.java)
    }

    private val runnableService: Runnable = object : Runnable {
        override fun run() {
            fetchLastTelemetry()
            handler?.postDelayed(this, DEFAULT_SYNC_INTERVAL)
        }
    }

    private fun getToken() {
        val credentials = Credentials().apply {
            username = USER_THB
            password = PASS_THB
        }

        authApi.postAuthorizationBearer(credentials)?.enqueue(object : Callback<AuthorizationBearer?> {
            override fun onResponse(
                call: Call<AuthorizationBearer?>,
                response: Response<AuthorizationBearer?>
            ) {
                response.body()?.let { authorizationBearer ->
                    token = BEARER_TOKEN + authorizationBearer.token
                }
            }

            override fun onFailure(call: Call<AuthorizationBearer?>, t: Throwable) {
            }
        })
    }

    private fun fetchLastTelemetry() {
        telemetryApi.getLastTelemetry("test")
            ?.enqueue(object : Callback<Map<String, Measurement>?> {
                override fun onResponse(call: Call<Map<String, Measurement>?>, response: Response<Map<String, Measurement>?>) {
                    val armarioCompleto = response.body()

                    if (armarioCompleto != null) {
                        val baldaDeMiPlanta = character?.baldaId ?: "balda_1"
                        val telemetriaFiltrada = armarioCompleto[baldaDeMiPlanta]

                        if (telemetriaFiltrada != null) {
                            // 1. Calculamos las anomalías reales en base a la planta actual
                            val statusList = CharacterStatus.getCharacterStatusList(telemetriaFiltrada, character)

                            // 2. Le pasamos al ViewModel la telemetría y la lista de estados YA calculada
                            tamamochiViewModel?.setInternalEnvironment(telemetriaFiltrada)
                            tamamochiViewModel?.setCharacterStatus(statusList)

                            // 3. Procesamos el daño
                            handleLifeDrain(statusList)
                        }
                    }
                }

                override fun onFailure(call: Call<Map<String, Measurement>?>, t: Throwable) {
                    Log.e(TAG, "Error de red conectando al Armario: ${t.message}")
                }
            })
    }

    inner class LocalBinder : Binder() {
        val service: TamamochiPollingService
            get() = this@TamamochiPollingService
    }

    override fun onBind(intent: Intent): IBinder? {
        super.onBind(intent)
        return mBinder
    }

    override fun onCreate() {
        super.onCreate()
        getToken()
        tamamochiViewModel = TamamochiViewModel.getInstance()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelId = "permanence"
            val chan = NotificationChannel(
                channelId,
                "Background Service",
                NotificationManager.IMPORTANCE_NONE
            ).apply {
                lightColor = Color.BLUE
                lockscreenVisibility = Notification.VISIBILITY_PRIVATE
            }

            val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager?
            manager?.createNotificationChannel(chan)

            val notification = NotificationCompat.Builder(this, channelId)
                .setOngoing(true)
                .setContentTitle(getString(R.string.txtAppRunningInBackground))
                .setPriority(NotificationCompat.PRIORITY_MIN)
                .setCategory(Notification.CATEGORY_SERVICE)
                .build()

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(2, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
            } else {
                startForeground(2, notification)
            }
        } else {
            @Suppress("DEPRECATION")
            startForeground(1, Notification())
        }

        tamamochiViewModel?.character?.observe(this) { observerCharacter ->
            character = observerCharacter
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        handler = Handler(Looper.getMainLooper())
        handler?.postDelayed(runnableService, 3000)
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
    }

    private fun handleLifeDrain(characterStatusList: MutableList<CharacterStatus>) {
        val currentChar = character ?: return
        val currentUser = tamamochiViewModel?.currentUser ?: return

        if (currentChar.alive == true) {
            val characterAge = CharacterAge.getCharacterAge(currentChar.characterBirthDate)

            if (characterAge == CharacterAge.DEAD) {
                currentChar.life = 0
                currentChar.alive = false
                CharacterRepository.getInstance().saveCharacter(currentChar, currentUser.uid)
                Handler(Looper.getMainLooper()).post {
                    tamamochiViewModel?.setCharacter(currentChar)
                }
                return
            }

            var currentLifeDouble = (currentChar.life ?: 100).toDouble()

            for (status in characterStatusList) {
                val drainPerTick = status.lifeDrainPerMinute / 6.0
                currentLifeDouble -= (drainPerTick * characterAge.drainMultiplier)
            }

            if (characterStatusList.isEmpty() && currentLifeDouble < 100) {
                currentLifeDouble += 0.25
            }
            if (currentLifeDouble <= 0) {
                currentLifeDouble = 0.0
            } else if (currentLifeDouble > 100) {
                currentLifeDouble = 100.0
            }

            val newLifeInt = currentLifeDouble.toInt()

            if (newLifeInt <= 0 && currentChar.alive == true) {
                currentChar.life = 0
                currentChar.alive = false
                CharacterRepository.getInstance().saveCharacter(currentChar, currentUser.uid)
                Handler(Looper.getMainLooper()).post {
                    tamamochiViewModel?.setCharacter(currentChar)
                }
            }
            else if (newLifeInt != currentChar.life && currentChar.alive == true) {
                currentChar.life = newLifeInt
                CharacterRepository.getInstance().saveCharacter(currentChar, currentUser.uid)
                Handler(Looper.getMainLooper()).post {
                    tamamochiViewModel?.setCharacter(currentChar)
                }
            }
        }
    }

    companion object {
        const val TAG: String = "MiW - MeasurementService"
        private const val API_LOGIN_POST = "http://10.0.2.2:8000/api/auth/"
        private const val API_BASE_GET = "http://10.0.2.2:8000/api/plugins/telemetry/DEVICE/"
        private const val BEARER_TOKEN = "Bearer "
        private const val DEVICE_ID = "cf87adf0-dc76-11ec-b1ed-e5d3f0ce866e"
        private const val USER_THB = "studentupm2022@gmail.com"
        private const val PASS_THB = "student"
        const val DEFAULT_SYNC_INTERVAL: Long = 10 * 1000L
    }
}