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
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import es.upm.miw.tamamochi.R
import es.upm.miw.tamamochi.domain.model.Character
import es.upm.miw.tamamochi.domain.model.CharacterAge
import es.upm.miw.tamamochi.domain.model.CharacterStatus
import es.upm.miw.tamamochi.domain.model.TamamochiViewModel
import es.upm.miw.tamamochi.domain.model.pojos.measurements.Measurement
import java.util.Locale
import kotlin.collections.firstOrNull

class GameMainActivity : Fragment() {
    private var tamamochiViewModel: TamamochiViewModel? = null
    var character: Character? = null
    var characterStatusList: MutableList<CharacterStatus>? = null

    private var handler: Handler? = null
    private var viewRoot: View? = null
    private var isDeathAlertShown = false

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

        view.findViewById<TextView>(R.id.tvCharacterName).text = getString(R.string.txtSyncing)
        view.findViewById<TextView>(R.id.tvStatus).text = getString(R.string.txtSearchingCrop)
        view.findViewById<TextView>(R.id.tvResolution).visibility = View.GONE

        tamamochiViewModel?.character?.observe(viewLifecycleOwner) { newCharacter ->
            character = newCharacter
            if (newCharacter != null) {
                initializeCharacter(view)
            } else {
                view.findViewById<TextView>(R.id.tvCharacterName).text = getString(R.string.txtNoActiveCrop)
                view.findViewById<TextView>(R.id.tvCharacterAge).text = getString(R.string.txtZeroDays)
                view.findViewById<TextView>(R.id.tvStatus).text = getString(R.string.txtNoCropDetected)
                view.findViewById<TextView>(R.id.tvResolution).visibility = View.VISIBLE
                view.findViewById<TextView>(R.id.tvResolution).text = getString(R.string.txtGoToCreate)
                updateRPGHearts(view, 0)

                view.findViewById<com.google.android.material.card.MaterialCardView>(R.id.statusCard).setOnClickListener {
                    findNavController().navigate(R.id.characterCreationFragment)
                }
            }
        }

        setupObservers(view)
        startLoops(view)
    }

    private fun setupObservers(view: View) {
        tamamochiViewModel?.characterStatusList?.observe(viewLifecycleOwner) { statusList ->
            characterStatusList = statusList as? MutableList<CharacterStatus>
            if (character?.alive == true) {
                showStatus(view)
            }
        }

        tamamochiViewModel?.internalEnvironment?.observe(viewLifecycleOwner) { environment ->
            if (environment != null) updateInternalEnvironmentData(view, environment)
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

        handler?.post(runnableUpdateCharacter)
    }

    private fun updateInternalEnvironmentData(view: View, internalEnvironment: Measurement) {
        // Leemos la telemetría de forma segura (asumiendo que las clases N, P, K y Ph tienen el atributo .value)
        val tempVal = internalEnvironment.temperature?.firstOrNull()?.value?.toString() ?: "N/A"
        val humVal = internalEnvironment.humidity?.firstOrNull()?.value?.toString() ?: "N/A"
        val lightVal = internalEnvironment.light?.firstOrNull()?.value?.toString() ?: "N/A"
        val co2Val = internalEnvironment.co2?.firstOrNull()?.value?.toString() ?: "N/A"

        val phVal = internalEnvironment.ph?.firstOrNull()?.value?.toString() ?: "N/A"
        val nVal = internalEnvironment.n?.firstOrNull()?.value?.toString() ?: "0"
        val pVal = internalEnvironment.p?.firstOrNull()?.value?.toString() ?: "0"
        val kVal = internalEnvironment.k?.firstOrNull()?.value?.toString() ?: "0"

        // Inyectamos en la interfaz usando strings.xml para internacionalización correcta
        view.findViewById<TextView>(R.id.tvTemperature).text = getString(R.string.format_temp, tempVal)
        view.findViewById<TextView>(R.id.tvHumidity).text = getString(R.string.format_hum, humVal)
        view.findViewById<TextView>(R.id.tvLight).text = getString(R.string.format_light, lightVal)
        view.findViewById<TextView>(R.id.tvCo2).text = getString(R.string.format_co2, co2Val)
        view.findViewById<TextView>(R.id.tvPh).text = phVal
        view.findViewById<TextView>(R.id.tvNpk).text = getString(R.string.format_npk, nVal, pVal, kVal)
    }

    fun initializeCharacter(view: View) {
        val currentChar = character ?: return

        view.findViewById<TextView>(R.id.tvCharacterName).text = currentChar.characterName
        view.findViewById<TextView>(R.id.tvCharacterType).text = currentChar.characterType.toString()
        view.findViewById<TextView>(R.id.tvCharacterAge).text = "${getString(R.string.txtDays)}: ${currentChar.characterAgeDays}"

        val rawBalda = currentChar.baldaId?.replace("_", " ")?.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
        if (rawBalda != null) {
            view.findViewById<TextView>(R.id.tvBalda).text = getString(R.string.txtLocationPrefix, rawBalda)
        } else {
            view.findViewById<TextView>(R.id.tvBalda).text = getString(R.string.txtLocationUnknown)
        }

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
        val statusBackground = view.findViewById<LinearLayout>(R.id.statusBackground)
        val tvStatus = view.findViewById<TextView>(R.id.tvStatus)
        val tvResolution = view.findViewById<TextView>(R.id.tvResolution)
        val currentChar = character

        if (currentChar != null) {
            if (currentChar.alive == true) {
                // Reset de la bandera por si creamos una planta nueva
                isDeathAlertShown = false

                val statusList = characterStatusList
                if (!statusList.isNullOrEmpty()) {
                    val currentStatus = statusList[0]
                    statusBackground.background = ContextCompat.getDrawable(requireContext(), R.drawable.bg_alert_card)
                    tvStatus.text = getString(R.string.format_alert, getString(currentStatus.issueStringId))
                    tvResolution.visibility = View.VISIBLE
                    tvResolution.text = getString(R.string.txtActionRequired, getString(currentStatus.resolutionStringId))
                } else {
                    statusBackground.background = ContextCompat.getDrawable(requireContext(), R.drawable.bg_glass_card)
                    tvStatus.text = getString(R.string.txtAllGood)
                    tvResolution.visibility = View.GONE
                }
            } else {
                // ESTADO: PLANTA MUERTA (100% Internacionalizado)
                statusBackground.background = ContextCompat.getDrawable(requireContext(), R.drawable.bg_alert_card)
                tvStatus.text = getString(R.string.txtCropLostAlert)
                tvResolution.visibility = View.VISIBLE
                tvResolution.text = getString(R.string.txtCropLostReason)

                // Solo mostramos el AlertDialog una vez por muerte
                if (!isDeathAlertShown) {
                    isDeathAlertShown = true
                    android.app.AlertDialog.Builder(requireContext())
                        .setTitle(getString(R.string.txtCropLostTitle))
                        .setMessage(getString(R.string.txtCropLostMessage))
                        .setPositiveButton(getString(R.string.txtUnderstood), null)
                        .show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        handler?.removeCallbacksAndMessages(null)
        viewRoot = null
    }

    companion object {
        const val DEFAULT_SYNC_INTERVAL: Long = 10 * 1000L
    }
}