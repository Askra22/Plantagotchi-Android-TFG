package es.upm.miw.tamamochi.activities

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ListView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseUser
import es.upm.miw.tamamochi.R
import es.upm.miw.tamamochi.domain.model.Character
import es.upm.miw.tamamochi.domain.model.TamamochiViewModel
import es.upm.miw.tamamochi.domain.repositories.CharacterRepository
import es.upm.miw.tamamochi.view.CharacterListViewAdapter

class CharacterListActivity : Fragment() {
    private var characterRepository: CharacterRepository? = null
    private var tamamochiViewModel: TamamochiViewModel? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.activity_character_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tamamochiViewModel = TamamochiViewModel.getInstance()
        characterRepository = CharacterRepository.getInstance()

        val currentUser: FirebaseUser? = tamamochiViewModel?.currentUser

        if (currentUser != null) {
            characterRepository?.findByUid(currentUser.uid)?.observe(viewLifecycleOwner) { characters ->
                val lvCharacters = view.findViewById<ListView>(R.id.lvCharacters)

                lvCharacters.adapter = CharacterListViewAdapter(
                    requireContext(),
                    characters as MutableList<Character>?
                ) { selectedCharacter ->
                    tamamochiViewModel?.setCharacter(selectedCharacter)
                    findNavController().navigate(R.id.gameMainFragment)
                }
            }
        }
    }
}