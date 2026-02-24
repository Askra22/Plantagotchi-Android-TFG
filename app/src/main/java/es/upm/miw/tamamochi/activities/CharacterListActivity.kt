package es.upm.miw.tamamochi.activities

import android.os.Bundle
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import com.google.firebase.auth.FirebaseUser
import es.upm.miw.tamamochi.R
import es.upm.miw.tamamochi.domain.model.Character
import es.upm.miw.tamamochi.domain.model.TamamochiViewModel
import es.upm.miw.tamamochi.domain.repositories.CharacterRepository
import es.upm.miw.tamamochi.view.CharacterListViewAdapter

class CharacterListActivity : AppCompatActivity() {
    var characterRepository: CharacterRepository? = null
    var tamamochiViewModel: TamamochiViewModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_character_list)
        tamamochiViewModel = TamamochiViewModel.getInstance()
        characterRepository = CharacterRepository.getInstance()
    }

    override fun onStart() {
        super.onStart()

        // 1. Usamos Safe Calls (?.) en lugar de forzar desempaquetados (!!)
        val currentUser: FirebaseUser? = tamamochiViewModel?.currentUser

        if (currentUser != null) {
            // 2. Kotlin nos permite usar property access (currentUser.uid en vez de getUid())
            // 3. Reemplazamos el 'object : Observer' verboso por una función Lambda limpia
            characterRepository?.findByUid(currentUser.uid)?.observe(this) { characters ->
                val lvCharacters = findViewById<ListView>(R.id.lvCharacters)

                // 4. Property access para el adaptador
                lvCharacters.adapter = CharacterListViewAdapter(
                    applicationContext,
                    characters as MutableList<Character>?
                )
            }
        }
    }
}
