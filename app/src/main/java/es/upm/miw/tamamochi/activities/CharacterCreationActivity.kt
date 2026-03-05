package es.upm.miw.tamamochi.activities

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.content.res.AppCompatResources
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.slider.RangeSlider
import com.google.android.material.switchmaterial.SwitchMaterial
import es.upm.miw.tamamochi.R
import es.upm.miw.tamamochi.domain.model.Character
import es.upm.miw.tamamochi.domain.model.CharacterType
import es.upm.miw.tamamochi.domain.model.TamamochiViewModel
import es.upm.miw.tamamochi.domain.repositories.CharacterRepository
import java.util.Date

class CharacterCreationActivity : Fragment() {
    private var tamamochiViewModel: TamamochiViewModel? = null
    private var characterTypeIndex = 0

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

        setupSliders()
        setupSwitches()
        setCharacterInSelector(characterTypeIndex)
        setButtonListeners(view)
    }

    private fun setupSliders() {
        sliderTemp.setValues(15.0f, 22.0f)
        sliderPh.setValues(5.5f, 6.5f)
        sliderHumidity.setValues(40.0f, 60.0f)
        sliderLight.setValues(5000.0f, 15000.0f)
        sliderCo2.setValues(400.0f, 800.0f)
        sliderN.setValues(10.0f, 15.0f)
        sliderP.setValues(3.0f, 6.0f)
        sliderK.setValues(6.0f, 10.0f)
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
    }

    private fun setButtonListeners(view: View) {
        view.findViewById<Button>(R.id.selectNextButton).setOnClickListener { manageSelectionIndex(++characterTypeIndex) }
        view.findViewById<Button>(R.id.selectPrevButton).setOnClickListener { manageSelectionIndex(--characterTypeIndex) }
        view.findViewById<Button>(R.id.createButton).setOnClickListener {
            createCharacter()
            findNavController().navigate(R.id.gameMainFragment)
        }
    }

    private fun createCharacter() {
        val user = tamamochiViewModel?.currentUser

        if (user != null) {
            val character = Character(
                CharacterType.values()[characterTypeIndex],
                etCharacter.text.toString(),
                Date(),
                if (switchTemp.isChecked) sliderTemp.values[0] else null,
                if (switchTemp.isChecked) sliderTemp.values[1] else null,
                if (switchPh.isChecked) sliderPh.values[0] else null,
                if (switchPh.isChecked) sliderPh.values[1] else null,
                if (switchHumidity.isChecked) sliderHumidity.values[0] else null,
                if (switchHumidity.isChecked) sliderHumidity.values[1] else null,
                if (switchLight.isChecked) sliderLight.values[0] else null,
                if (switchLight.isChecked) sliderLight.values[1] else null,
                if (switchCo2.isChecked) sliderCo2.values[0] else null,
                if (switchCo2.isChecked) sliderCo2.values[1] else null,
                if (switchN.isChecked) sliderN.values[0] else null,
                if (switchN.isChecked) sliderN.values[1] else null,
                if (switchP.isChecked) sliderP.values[0] else null,
                if (switchP.isChecked) sliderP.values[1] else null,
                if (switchK.isChecked) sliderK.values[0] else null,
                if (switchK.isChecked) sliderK.values[1] else null
            )

            val savedCharacter = CharacterRepository.getInstance().saveCharacter(character, user.uid)
            tamamochiViewModel?.setCharacter(savedCharacter)
        }
    }

    private fun manageSelectionIndex(i: Int) {
        characterTypeIndex = Math.floorMod(i, CharacterType.values().size)
        setCharacterInSelector(characterTypeIndex)
    }
}