package es.upm.miw.tamamochi.activities

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.content.res.AppCompatResources
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.slider.RangeSlider
import com.google.android.material.switchmaterial.SwitchMaterial
import es.upm.miw.tamamochi.R
import es.upm.miw.tamamochi.domain.model.Character
import es.upm.miw.tamamochi.domain.model.CharacterType
import es.upm.miw.tamamochi.domain.model.TamamochiViewModel
import es.upm.miw.tamamochi.domain.model.pojos.measurements.ActuatorCommand
import es.upm.miw.tamamochi.domain.repositories.CharacterRepository
import es.upm.miw.tamamochi.domain.services.device.ISpikeRESTAPIService
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.Date

class CharacterCreationActivity : Fragment() {
    private var tamamochiViewModel: TamamochiViewModel? = null
    private var characterTypeIndex = 0
    private var allCharacters: List<Character> = listOf()

    private lateinit var spinnerPreset: Spinner
    private lateinit var rgBalda: RadioGroup
    private lateinit var ivCharacter: ImageView
    private lateinit var tvCharacter: TextView
    private lateinit var etCharacter: EditText

    private lateinit var sliderTemp: RangeSlider
    private lateinit var sliderPh: RangeSlider
    private lateinit var sliderHumidity: RangeSlider
    private lateinit var sliderLight: RangeSlider
    private lateinit var sliderCo2: RangeSlider
    private lateinit var sliderN: RangeSlider
    private lateinit var sliderP: RangeSlider
    private lateinit var sliderK: RangeSlider

    private lateinit var switchTemp: SwitchMaterial
    private lateinit var switchPh: SwitchMaterial
    private lateinit var switchHumidity: SwitchMaterial
    private lateinit var switchLight: SwitchMaterial
    private lateinit var switchCo2: SwitchMaterial
    private lateinit var switchN: SwitchMaterial
    private lateinit var switchP: SwitchMaterial
    private lateinit var switchK: SwitchMaterial

    private val actionApi: ISpikeRESTAPIService by lazy {
        val interceptor = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }
        val client = OkHttpClient.Builder().addInterceptor(interceptor).build()
        Retrofit.Builder()
            .client(client)
            .baseUrl(API_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ISpikeRESTAPIService::class.java)
    }

    data class PresetData(
        val minTemp: Float, val maxTemp: Float, val warnMinTemp: Float, val warnMaxTemp: Float,
        val minHum: Float, val maxHum: Float, val warnMinHum: Float, val warnMaxHum: Float,
        val minLight: Float, val maxLight: Float, val warnMinLight: Float, val warnMaxLight: Float,
        val minCo2: Float, val maxCo2: Float, val warnMinCo2: Float, val warnMaxCo2: Float,
        val minPh: Float, val maxPh: Float, val warnMinPh: Float, val warnMaxPh: Float,
        val n: Float, val p: Float, val k: Float
    )

    private val presetDataMap = mapOf(
        CharacterType.LECHUGA to PresetData(18f, 22f, 15f, 25f, 50f, 70f, 40f, 80f, 400f, 600f, 300f, 800f, 400f, 800f, 350f, 1000f, 5.5f, 6.0f, 5.0f, 6.5f, 150f, 50f, 200f),
        CharacterType.FRESA to PresetData(15f, 20f, 10f, 25f, 60f, 75f, 50f, 85f, 400f, 800f, 300f, 1000f, 400f, 800f, 350f, 1000f, 5.5f, 6.0f, 5.0f, 6.5f, 100f, 50f, 150f),
        CharacterType.TOMATE to PresetData(20f, 25f, 15f, 30f, 50f, 70f, 40f, 85f, 600f, 1000f, 400f, 1200f, 600f, 1000f, 400f, 1200f, 5.5f, 6.5f, 5.0f, 7.0f, 200f, 60f, 300f),
        CharacterType.PEPINO to PresetData(22f, 28f, 18f, 32f, 60f, 80f, 50f, 90f, 600f, 1000f, 400f, 1200f, 600f, 1000f, 400f, 1200f, 5.5f, 6.0f, 5.0f, 6.5f, 200f, 60f, 250f),
        CharacterType.PIMIENTO to PresetData(21f, 26f, 18f, 30f, 50f, 70f, 40f, 80f, 600f, 1000f, 400f, 1200f, 600f, 1000f, 400f, 1200f, 5.5f, 6.5f, 5.0f, 7.0f, 180f, 60f, 250f),
        CharacterType.APIO to PresetData(15f, 21f, 10f, 25f, 60f, 80f, 50f, 85f, 400f, 800f, 300f, 1000f, 400f, 800f, 350f, 1000f, 6.0f, 6.5f, 5.5f, 7.0f, 150f, 50f, 200f),
        CharacterType.MENTA to PresetData(18f, 24f, 12f, 28f, 50f, 70f, 40f, 80f, 400f, 800f, 300f, 1000f, 400f, 800f, 350f, 1000f, 5.5f, 6.5f, 5.0f, 7.0f, 150f, 40f, 200f),
        CharacterType.ALBAHACA to PresetData(20f, 25f, 15f, 30f, 40f, 60f, 30f, 70f, 500f, 800f, 350f, 1000f, 400f, 800f, 350f, 1000f, 5.5f, 6.5f, 5.0f, 7.0f, 150f, 50f, 200f),
        CharacterType.ESPINACA to PresetData(15f, 20f, 10f, 24f, 50f, 70f, 40f, 80f, 300f, 600f, 200f, 800f, 400f, 800f, 350f, 1000f, 5.5f, 6.5f, 5.0f, 7.0f, 180f, 50f, 200f),
        CharacterType.CILANTRO to PresetData(15f, 22f, 10f, 25f, 50f, 70f, 40f, 80f, 300f, 600f, 200f, 800f, 400f, 800f, 350f, 1000f, 6.0f, 6.7f, 5.5f, 7.2f, 150f, 50f, 200f)
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.activity_character_creation, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tamamochiViewModel = TamamochiViewModel.getInstance()
        characterTypeIndex = 0

        spinnerPreset = view.findViewById(R.id.spinnerPreset)
        rgBalda = view.findViewById(R.id.rgBalda)
        ivCharacter = view.findViewById(R.id.ivCharacter)
        tvCharacter = view.findViewById(R.id.tvCharacter)
        etCharacter = view.findViewById(R.id.etCharacter)

        sliderTemp = view.findViewById(R.id.sliderTemp)
        sliderPh = view.findViewById(R.id.sliderPh)
        sliderHumidity = view.findViewById(R.id.sliderHumidity)
        sliderLight = view.findViewById(R.id.sliderLight)
        sliderCo2 = view.findViewById(R.id.sliderCo2)
        sliderN = view.findViewById(R.id.sliderN)
        sliderP = view.findViewById(R.id.sliderP)
        sliderK = view.findViewById(R.id.sliderK)

        switchTemp = view.findViewById(R.id.switchTemp)
        switchPh = view.findViewById(R.id.switchPh)
        switchHumidity = view.findViewById(R.id.switchHumidity)
        switchLight = view.findViewById(R.id.switchLight)
        switchCo2 = view.findViewById(R.id.switchCo2)
        switchN = view.findViewById(R.id.switchN)
        switchP = view.findViewById(R.id.switchP)
        switchK = view.findViewById(R.id.switchK)

        setupSpinner()
        setupSwitches()
        setCharacterInSelector(characterTypeIndex)
        setButtonListeners(view)

        autoFillSliders(CharacterType.values()[characterTypeIndex])

        val currentUser = tamamochiViewModel?.currentUser
        if (currentUser != null) {
            CharacterRepository.getInstance().findByUid(currentUser.uid).observe(viewLifecycleOwner) { characters ->
                allCharacters = characters as? List<Character> ?: emptyList()
            }
        }
    }

    private fun setupSpinner() {
        val presetNames = CharacterType.values().map { it.name }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, presetNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerPreset.adapter = adapter

        spinnerPreset.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                if (characterTypeIndex != position) {
                    characterTypeIndex = position
                    setCharacterInSelector(characterTypeIndex)
                    autoFillSliders(CharacterType.values()[characterTypeIndex])
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun safeSetSliderValues(slider: RangeSlider, min: Float, max: Float) {
        val safeMin = min.coerceAtLeast(slider.valueFrom)
        val safeMax = max.coerceAtMost(slider.valueTo).coerceAtLeast(safeMin)
        if (safeMin <= safeMax) {
            slider.setValues(safeMin, safeMax)
        }
    }

    private fun autoFillSliders(type: CharacterType) {
        val defaultPreset = PresetData(20f, 25f, 15f, 30f, 50f, 70f, 40f, 80f, 400f, 800f, 300f, 1000f, 400f, 800f, 350f, 1000f, 5.5f, 6.5f, 5.0f, 7.0f, 150f, 50f, 200f)
        val preset = presetDataMap[type] ?: defaultPreset

        switchTemp.isChecked = true
        safeSetSliderValues(sliderTemp, preset.minTemp, preset.maxTemp)

        switchPh.isChecked = true
        safeSetSliderValues(sliderPh, preset.minPh, preset.maxPh)

        switchHumidity.isChecked = true
        safeSetSliderValues(sliderHumidity, preset.minHum, preset.maxHum)

        switchLight.isChecked = true
        safeSetSliderValues(sliderLight, preset.minLight, preset.maxLight)

        switchCo2.isChecked = true
        safeSetSliderValues(sliderCo2, preset.minCo2, preset.maxCo2)

        switchN.isChecked = true
        safeSetSliderValues(sliderN, (preset.n - 10f).coerceAtLeast(0f), preset.n + 10f)

        switchP.isChecked = true
        safeSetSliderValues(sliderP, (preset.p - 5f).coerceAtLeast(0f), preset.p + 5f)

        switchK.isChecked = true
        safeSetSliderValues(sliderK, (preset.k - 10f).coerceAtLeast(0f), preset.k + 10f)
    }

    private fun setupSwitches() {
        val switchMap = mapOf(
            switchTemp to sliderTemp,
            switchPh to sliderPh,
            switchHumidity to sliderHumidity,
            switchLight to sliderLight,
            switchCo2 to sliderCo2,
            switchN to sliderN,
            switchP to sliderP,
            switchK to sliderK
        )

        for ((switchBtn, slider) in switchMap) {
            switchBtn.setOnCheckedChangeListener { _, isChecked ->
                slider.visibility = if (isChecked) View.VISIBLE else View.GONE
            }
        }
    }

    private fun setCharacterInSelector(currentCharacterTypeIndex: Int) {
        val characterType = CharacterType.values()[currentCharacterTypeIndex]
        ivCharacter.setImageDrawable(AppCompatResources.getDrawable(requireContext(), characterType.adultDrawableId))
        tvCharacter.text = characterType.toString()
        etCharacter.setText(characterType.toString())
    }

    private fun setButtonListeners(view: View) {
        view.findViewById<Button>(R.id.selectNextButton).setOnClickListener { manageSelectionIndex(++characterTypeIndex) }
        view.findViewById<Button>(R.id.selectPrevButton).setOnClickListener { manageSelectionIndex(--characterTypeIndex) }
        view.findViewById<Button>(R.id.createButton).setOnClickListener {
            attemptCreateCharacter()
        }
    }

    private fun attemptCreateCharacter() {
        val baldaSeleccionada = when (rgBalda.checkedRadioButtonId) {
            R.id.rbBalda1 -> "balda_1"
            R.id.rbBalda2 -> "balda_2"
            R.id.rbBalda3 -> "balda_3"
            else -> "balda_1"
        }

        val isBaldaOccupied = allCharacters.any { it.baldaId == baldaSeleccionada && it.alive == true }

        if (isBaldaOccupied) {
            Toast.makeText(
                requireContext(),
                getString(R.string.toastShelfOccupied),
                Toast.LENGTH_SHORT
            ).show()
        } else {
            val tipoCultivo = CharacterType.values()[characterTypeIndex].name
            val command = ActuatorCommand(baldaSeleccionada, "set_cultivo", null, tipoCultivo)

            actionApi.sendActuatorCommand(DEVICE_ID, command)?.enqueue(object : Callback<Any> {
                override fun onResponse(call: Call<Any>, response: Response<Any>) {}
                override fun onFailure(call: Call<Any>, t: Throwable) {}
            })

            createCharacter(baldaSeleccionada)
            findNavController().navigate(R.id.gameMainFragment)
        }
    }

    private fun createCharacter(baldaSeleccionada: String) {
        val user = tamamochiViewModel?.currentUser
        if (user != null) {
            val selectedType = CharacterType.values()[characterTypeIndex]
            val currentPreset = presetDataMap[selectedType]

            val tempMin = if (switchTemp.isChecked && sliderTemp.values.isNotEmpty()) sliderTemp.values[0] else null
            val tempMax = if (switchTemp.isChecked && sliderTemp.values.size > 1) sliderTemp.values[1] else tempMin
            val warnTempMin = if (tempMin != null) (currentPreset?.warnMinTemp ?: (tempMin - 3f)) else null
            val warnTempMax = if (tempMax != null) (currentPreset?.warnMaxTemp ?: (tempMax + 3f)) else null

            val phMin = if (switchPh.isChecked && sliderPh.values.isNotEmpty()) sliderPh.values[0] else null
            val phMax = if (switchPh.isChecked && sliderPh.values.size > 1) sliderPh.values[1] else phMin
            val warnPhMin = if (phMin != null) (currentPreset?.warnMinPh ?: (phMin - 0.5f)) else null
            val warnPhMax = if (phMax != null) (currentPreset?.warnMaxPh ?: (phMax + 0.5f)) else null

            val humMin = if (switchHumidity.isChecked && sliderHumidity.values.isNotEmpty()) sliderHumidity.values[0] else null
            val humMax = if (switchHumidity.isChecked && sliderHumidity.values.size > 1) sliderHumidity.values[1] else humMin
            val warnHumMin = if (humMin != null) (currentPreset?.warnMinHum ?: (humMin - 10f)) else null
            val warnHumMax = if (humMax != null) (currentPreset?.warnMaxHum ?: (humMax + 10f)) else null

            val lightMin = if (switchLight.isChecked && sliderLight.values.isNotEmpty()) sliderLight.values[0] else null
            val lightMax = if (switchLight.isChecked && sliderLight.values.size > 1) sliderLight.values[1] else lightMin
            val warnLightMin = if (lightMin != null) (currentPreset?.warnMinLight ?: (lightMin - 500f)) else null
            val warnLightMax = if (lightMax != null) (currentPreset?.warnMaxLight ?: (lightMax + 500f)) else null

            val co2Min = if (switchCo2.isChecked && sliderCo2.values.isNotEmpty()) sliderCo2.values[0] else null
            val co2Max = if (switchCo2.isChecked && sliderCo2.values.size > 1) sliderCo2.values[1] else co2Min
            val warnCo2Min = if (co2Min != null) (currentPreset?.warnMinCo2 ?: (co2Min - 50f)) else null
            val warnCo2Max = if (co2Max != null) (currentPreset?.warnMaxCo2 ?: (co2Max + 200f)) else null

            val nMin = if (switchN.isChecked && sliderN.values.isNotEmpty()) sliderN.values[0] else null
            val nMax = if (switchN.isChecked && sliderN.values.size > 1) sliderN.values[1] else nMin
            val pMin = if (switchP.isChecked && sliderP.values.isNotEmpty()) sliderP.values[0] else null
            val pMax = if (switchP.isChecked && sliderP.values.size > 1) sliderP.values[1] else pMin
            val kMin = if (switchK.isChecked && sliderK.values.isNotEmpty()) sliderK.values[0] else null
            val kMax = if (switchK.isChecked && sliderK.values.size > 1) sliderK.values[1] else kMin

            val character = Character(
                selectedType,
                etCharacter.text.toString(),
                Date(),
                baldaSeleccionada,
                tempMin, tempMax, warnTempMin, warnTempMax,
                phMin, phMax, warnPhMin, warnPhMax,
                humMin, humMax, warnHumMin, warnHumMax,
                lightMin, lightMax, warnLightMin, warnLightMax,
                co2Min, co2Max, warnCo2Min, warnCo2Max,
                nMin, nMax, pMin, pMax, kMin, kMax
            )

            val savedCharacter = CharacterRepository.getInstance().saveCharacter(character, user.uid)
            tamamochiViewModel?.setCharacter(savedCharacter)
        }
    }

    private fun manageSelectionIndex(i: Int) {
        val size = CharacterType.values().size
        characterTypeIndex = (i % size + size) % size

        spinnerPreset.setSelection(characterTypeIndex)
        setCharacterInSelector(characterTypeIndex)
        autoFillSliders(CharacterType.values()[characterTypeIndex])
    }

    companion object {
        private const val API_BASE_URL = "http://10.0.2.2:8000/api/plugins/telemetry/DEVICE/"
        private const val DEVICE_ID = "test"
    }
}