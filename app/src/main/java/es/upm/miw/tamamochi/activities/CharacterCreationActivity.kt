package es.upm.miw.tamamochi.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import es.upm.miw.tamamochi.R
import es.upm.miw.tamamochi.domain.model.Character
import es.upm.miw.tamamochi.domain.model.CharacterType
import es.upm.miw.tamamochi.domain.model.TamamochiViewModel
import es.upm.miw.tamamochi.domain.repositories.CharacterRepository
import java.util.Date

class CharacterCreationActivity : AppCompatActivity() {
    private var tamamochiViewModel: TamamochiViewModel? = null
    private var characterTypeIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_character_creation)
        tamamochiViewModel = TamamochiViewModel.getInstance()
        characterTypeIndex = 0
        setButtonListeners()
    }

    override fun onStart() {
        super.onStart()
        setCharacterInSelector(characterTypeIndex)
    }

    private fun setCharacterInSelector(currentCharacterTypeIndex: Int) {
        val ivCharacter = findViewById<ImageView>(R.id.ivCharacter)
        val tvCharacter = findViewById<TextView>(R.id.tvCharacter)
        val characterType = CharacterType.values()[currentCharacterTypeIndex]

        ivCharacter.setImageDrawable(
            AppCompatResources.getDrawable(
                applicationContext,
                characterType.adultDrawableId
            )
        )
        tvCharacter.text = characterType.toString()
    }

    private fun setButtonListeners() {
        findViewById<View>(R.id.selectNextButton).setOnClickListener {
            manageSelectionIndex(++characterTypeIndex)
        }

        findViewById<View>(R.id.selectPrevButton).setOnClickListener {
            manageSelectionIndex(--characterTypeIndex)
        }

        findViewById<View>(R.id.createButton).setOnClickListener {
            createCharacter()
            startActivity(Intent(this, GameMainActivity::class.java))
        }
    }

    private fun createCharacter() {
        val user = tamamochiViewModel?.currentUser

        if (user != null) {
            val etCharacter = findViewById<EditText>(R.id.etCharacter)
            val character = Character(
                CharacterType.values()[characterTypeIndex],
                etCharacter.text.toString(),
                Date()
            )
            val savedCharacter = CharacterRepository.getInstance()
                .saveCharacter(character, user.uid)

            tamamochiViewModel?.setCharacter(savedCharacter)
        }
    }

    private fun manageSelectionIndex(i: Int) {
        characterTypeIndex = Math.floorMod(i, CharacterType.values().size)
        setCharacterInSelector(characterTypeIndex)
    }
}