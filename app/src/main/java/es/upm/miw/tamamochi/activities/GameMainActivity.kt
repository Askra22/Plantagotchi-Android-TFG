package es.upm.miw.tamamochi.activities

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.squareup.picasso.Picasso
import es.upm.miw.tamamochi.R
import es.upm.miw.tamamochi.domain.model.Character
import es.upm.miw.tamamochi.domain.model.CharacterAge
import es.upm.miw.tamamochi.domain.model.CharacterStatus
import es.upm.miw.tamamochi.domain.model.TamamochiViewModel
import es.upm.miw.tamamochi.domain.model.pojos.measurements.Measurement

class GameMainActivity : AppCompatActivity() {
    private var tamamochiViewModel: TamamochiViewModel? = null
    var character: Character? = null
    var characterStatusList: MutableList<CharacterStatus>? = null

    private var handler: Handler? = null
    private var statusIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game_main)

        tamamochiViewModel = TamamochiViewModel.getInstance()

        tamamochiViewModel?.character?.observe(this) { newCharacter ->
            character = newCharacter
            initializeCharacter()
        }

        statusIndex = 0
        findViewById<LinearLayout>(R.id.statusLayout).setOnClickListener {
            showStatus()
        }
    }

    override fun onStart() {
        super.onStart()

        // El cast (as?) protege contra fallos de inferencia de tipos entre Java y Kotlin
        tamamochiViewModel?.characterStatusList?.observe(this) { statusList ->
            characterStatusList = statusList as? MutableList<CharacterStatus>
        }

        tamamochiViewModel?.internalEnvironment?.observe(this) { environment ->
            if (environment != null) updateInternalEnvironmentData(environment)
        }

        tamamochiViewModel?.externalEvironment?.observe(this) { externalWeather ->
            // Usamos firstOrNull() para no crashear si la lista del tiempo viene vacía
            externalWeather?.weather?.firstOrNull()?.icon?.let { icon ->
                val ivWeatherIcon = findViewById<ImageView>(R.id.weatherIcon)
                val iconUrl = "$WEATHER_ICON_URL$icon$WEATHER_ICON_FORMAT"
                Picasso.get().load(iconUrl).into(ivWeatherIcon)
            }
        }

        handler = Handler(Looper.getMainLooper())
        handler?.post(runnableUpdateCharacter)
        handler?.post(runnableShowCharacterStatus)
    }

    private fun updateInternalEnvironmentData(internalEnvironment: Measurement) {
        val tvTemperature = findViewById<TextView>(R.id.tvTemperature)
        val tvHumidity = findViewById<TextView>(R.id.tvHumidity)
        val tvLight = findViewById<TextView>(R.id.tvLight)
        val tvCo2 = findViewById<TextView>(R.id.tvCo2)

        // BUG CORREGIDO: Extraemos cada valor de su propio sensor de forma segura
        val tempVal = internalEnvironment.temperature?.firstOrNull()?.value ?: "N/A"
        val humVal = internalEnvironment.humidity?.firstOrNull()?.value ?: "N/A"
        val lightVal = internalEnvironment.light?.firstOrNull()?.value ?: "N/A"
        val co2Val = internalEnvironment.co2?.firstOrNull()?.value ?: "N/A"

        tvTemperature.text = "${getString(R.string.temperature)} $tempVal°C"
        tvHumidity.text = "${getString(R.string.humidity)} $humVal%"
        tvLight.text = "${getString(R.string.light)} $lightVal Lux"
        tvCo2.text = "${getString(R.string.co2)} $co2Val ppm"
    }

    fun initializeCharacter() {
        // Si el personaje es nulo, salimos de la función inmediatamente
        val currentChar = character ?: return

        val tvCharacterName = findViewById<TextView>(R.id.tvCharacterName)
        val tvCharacterAge = findViewById<TextView>(R.id.tvCharacterAge)
        val ivCharacter = findViewById<ImageView>(R.id.character)
        val tvHealthPoints = findViewById<TextView>(R.id.tvHealthPoints)

        val ageString = "${currentChar.characterAgeDays} ${getString(R.string.txtDays)}"
        tvCharacterName.text = currentChar.characterName
        tvCharacterAge.text = ageString

        val characterAge = if (currentChar.alive == true) {
            CharacterAge.getCharacterAge(currentChar.characterBirthDate)
        } else {
            CharacterAge.DEAD
        }

        currentChar.characterType?.getDrawableIdByAge(characterAge)?.let { drawableId ->
            ivCharacter.setImageResource(drawableId)
        }

        tvHealthPoints.text = "${currentChar.life} HP"
    }

    fun showStatus() {
        val tvStatus = findViewById<TextView>(R.id.tvStatus)
        val tvResolution = findViewById<TextView>(R.id.tvResolution)
        val tvStatusPage = findViewById<TextView>(R.id.tvStatusPage)
        val statusLayout = findViewById<LinearLayout>(R.id.statusLayout)

        val currentChar = character

        if (currentChar != null && currentChar.alive == true) {
            val statusList = characterStatusList
            if (!statusList.isNullOrEmpty()) {
                statusIndex = (statusIndex + 1) % statusList.size
                val currentStatus = statusList[statusIndex]
                tvStatus.text = getString(currentStatus.issueStringId)
                tvResolution.text = getString(currentStatus.resolutionStringId)
                tvStatusPage.text = "${statusIndex + 1} ${getString(R.string.statusPageSeparator)} ${statusList.size}"
            } else {
                tvStatus.text = getString(R.string.txtCharacterOk)
                tvResolution.text = ""
                tvStatusPage.text = ""
            }
        } else {
            tvStatus.text = getString(R.string.txtCharacterDead)
            tvResolution.setText(R.string.txtClickToRestart)
            tvStatusPage.text = ""
            statusLayout.setOnClickListener {
                val intent = Intent(applicationContext, CharacterCreationActivity::class.java)
                startActivity(intent)
            }
        }
    }

    private val runnableUpdateCharacter: Runnable = object : Runnable {
        override fun run() {
            if (character != null) {
                initializeCharacter()
            }
            handler?.postDelayed(this, DEFAULT_SYNC_INTERVAL)
        }
    }

    private val runnableShowCharacterStatus: Runnable = object : Runnable {
        override fun run() {
            showStatus()
            handler?.postDelayed(this, STATUS_SHOW_INTERVAL)
        }
    }

    companion object {
        const val DEFAULT_SYNC_INTERVAL: Long = 30 * 1000L
        const val STATUS_SHOW_INTERVAL: Long = 10 * 1000L
        private const val WEATHER_ICON_URL = "http://openweathermap.org/img/wn/"
        private const val WEATHER_ICON_FORMAT = "@2x.png"
    }
}