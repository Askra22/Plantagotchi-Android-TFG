package es.upm.miw.tamamochi.activities

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.squareup.picasso.Picasso
import es.upm.miw.tamamochi.R
import es.upm.miw.tamamochi.domain.model.Character
import es.upm.miw.tamamochi.domain.model.CharacterAge
import es.upm.miw.tamamochi.domain.model.CharacterStatus
import es.upm.miw.tamamochi.domain.model.TamamochiViewModel
import es.upm.miw.tamamochi.domain.model.pojos.measurements.Measurement

class GameMainActivity : Fragment() {
    private var tamamochiViewModel: TamamochiViewModel? = null
    var character: Character? = null
    var characterStatusList: MutableList<CharacterStatus>? = null

    private var handler: Handler? = null
    private var statusIndex = 0
    private var viewRoot: View? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        viewRoot = inflater.inflate(R.layout.activity_game_main, container, false)
        return viewRoot
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tamamochiViewModel = TamamochiViewModel.getInstance()

        // El estado de carga inicial por defecto
        view.findViewById<TextView>(R.id.tvCharacterName).text = "Sincronizando..."
        view.findViewById<TextView>(R.id.tvStatus).text = "Buscando cultivo en el armario..."
        view.findViewById<TextView>(R.id.tvResolution).visibility = View.GONE

        // Observador limpio y único
        tamamochiViewModel?.character?.observe(viewLifecycleOwner) { newCharacter ->
            character = newCharacter
            if (newCharacter != null) {
                initializeCharacter(view)
            } else {
                // Si la BD confirma que es nulo, significa que no hay cultivos activos
                view.findViewById<TextView>(R.id.tvCharacterName).text = "Sin Cultivo Activo"
                view.findViewById<TextView>(R.id.tvCharacterAge).text = "0 DÍAS"
                view.findViewById<TextView>(R.id.tvStatus).text = "No se ha detectado ningún cultivo activo."
                view.findViewById<TextView>(R.id.tvResolution).visibility = View.VISIBLE
                view.findViewById<TextView>(R.id.tvResolution).text = "Ir a Crear Cultivo"
                updateRPGHearts(view, 0)

                view.findViewById<LinearLayout>(R.id.statusLayout).setOnClickListener {
                    findNavController().navigate(R.id.characterCreationFragment)
                }
            }
        }

        statusIndex = 0
        view.findViewById<LinearLayout>(R.id.statusLayout).setOnClickListener {
            if (character?.alive == true) showStatus(view)
        }

        val drawerLayout = view.findViewById<androidx.drawerlayout.widget.DrawerLayout>(R.id.drawerLayout)
        val btnMenuSensores = view.findViewById<ImageView>(R.id.btnMenuSensores)
        btnMenuSensores.setOnClickListener {
            drawerLayout.openDrawer(androidx.core.view.GravityCompat.END)
        }

        setupObservers(view)
        startLoops(view)
    }

    private fun setupObservers(view: View) {
        tamamochiViewModel?.characterStatusList?.observe(viewLifecycleOwner) { statusList ->
            characterStatusList = statusList as? MutableList<CharacterStatus>
        }

        tamamochiViewModel?.internalEnvironment?.observe(viewLifecycleOwner) { environment ->
            if (environment != null) updateInternalEnvironmentData(view, environment)
        }

        tamamochiViewModel?.externalEvironment?.observe(viewLifecycleOwner) { externalWeather ->
            externalWeather?.weather?.firstOrNull()?.icon?.let { icon ->
                val ivWeatherIcon = view.findViewById<ImageView>(R.id.weatherIcon)
                val iconUrl = "$WEATHER_ICON_URL$icon$WEATHER_ICON_FORMAT"
                Picasso.get().load(iconUrl).into(ivWeatherIcon)
            }
        }
    }

    private fun startLoops(view: View) {
        handler = Handler(Looper.getMainLooper())

        val runnableUpdateCharacter = object : Runnable {
            override fun run() {
                if (character != null) initializeCharacter(view)
                handler?.postDelayed(this, DEFAULT_SYNC_INTERVAL)
            }
        }

        val runnableShowCharacterStatus = object : Runnable {
            override fun run() {
                if (character?.alive == true) showStatus(view)
                handler?.postDelayed(this, STATUS_SHOW_INTERVAL)
            }
        }

        handler?.post(runnableUpdateCharacter)
        handler?.post(runnableShowCharacterStatus)
    }

    private fun updateInternalEnvironmentData(view: View, internalEnvironment: Measurement) {
        val tempVal = internalEnvironment.temperature?.firstOrNull()?.value ?: "N/A"
        val humVal = internalEnvironment.humidity?.firstOrNull()?.value ?: "N/A"
        val lightVal = internalEnvironment.light?.firstOrNull()?.value ?: "N/A"
        val co2Val = internalEnvironment.co2?.firstOrNull()?.value ?: "N/A"

        view.findViewById<TextView>(R.id.tvTemperature).text = "${getString(R.string.temperature)} $tempVal°C"
        view.findViewById<TextView>(R.id.tvHumidity).text = "${getString(R.string.humidity)} $humVal%"
        view.findViewById<TextView>(R.id.tvLight).text = "${getString(R.string.light)} $lightVal Lux"
        view.findViewById<TextView>(R.id.tvCo2).text = "${getString(R.string.co2)} $co2Val ppm"

        view.findViewById<TextView>(R.id.tvPh).text = "pH: 6.2 (Óptimo)"
        view.findViewById<TextView>(R.id.tvNpk).text = "NPK: 12-4-8 (Estable)"
    }

    fun initializeCharacter(view: View) {
        val currentChar = character ?: return

        view.findViewById<TextView>(R.id.tvCharacterName).text = currentChar.characterName
        view.findViewById<TextView>(R.id.tvCharacterAge).text = "${currentChar.characterAgeDays} ${getString(R.string.txtDays)}"

        val characterAge = if (currentChar.alive == true) {
            CharacterAge.getCharacterAge(currentChar.characterBirthDate)
        } else {
            CharacterAge.DEAD
        }

        currentChar.characterType?.getDrawableIdByAge(characterAge)?.let { drawableId ->
            view.findViewById<ImageView>(R.id.character).setImageResource(drawableId)
        }

        updateRPGHearts(view, currentChar.life ?: 0)
    }

    private fun updateRPGHearts(view: View, life: Int) {
        val hearts = listOf(
            view.findViewById<ImageView>(R.id.heart1),
            view.findViewById<ImageView>(R.id.heart2),
            view.findViewById<ImageView>(R.id.heart3),
            view.findViewById<ImageView>(R.id.heart4),
            view.findViewById<ImageView>(R.id.heart5)
        )

        val activeHearts = (life / 20).coerceIn(0, 5)

        for (i in hearts.indices) {
            if (i < activeHearts) {
                hearts[i].alpha = 1.0f
            } else {
                hearts[i].alpha = 0.3f
            }
        }
    }

    fun showStatus(view: View) {
        val tvStatus = view.findViewById<TextView>(R.id.tvStatus)
        val tvResolution = view.findViewById<TextView>(R.id.tvResolution)
        val currentChar = character

        if (currentChar != null && currentChar.alive == true) {
            val statusList = characterStatusList
            if (!statusList.isNullOrEmpty()) {
                statusIndex = (statusIndex + 1) % statusList.size
                val currentStatus = statusList[statusIndex]

                tvStatus.text = "⚠️ Detecto una anomalía: ${getString(currentStatus.issueStringId)}"
                tvResolution.visibility = View.VISIBLE
                tvResolution.text = "Acción Recomendada: ${getString(currentStatus.resolutionStringId)}"
            } else {
                tvStatus.text = "Todo parece en orden. El cultivo está asimilando nutrientes correctamente."
                tvResolution.visibility = View.GONE
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        handler?.removeCallbacksAndMessages(null)
        viewRoot = null
    }

    companion object {
        const val DEFAULT_SYNC_INTERVAL: Long = 30 * 1000L
        const val STATUS_SHOW_INTERVAL: Long = 10 * 1000L
        private const val WEATHER_ICON_URL = "http://openweathermap.org/img/wn/"
        private const val WEATHER_ICON_FORMAT = "@2x.png"
    }
}