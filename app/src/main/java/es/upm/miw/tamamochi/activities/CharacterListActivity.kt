package es.upm.miw.tamamochi.activities

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ListView
import android.widget.RadioGroup
import android.widget.Toast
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
    private var allCharacters: List<Character> = listOf()
    private var showActive: Boolean = true
    private lateinit var lvCharacters: ListView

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
        lvCharacters = view.findViewById(R.id.lvCharacters)
        val rgFilter = view.findViewById<RadioGroup>(R.id.rgFilter)

        rgFilter.setOnCheckedChangeListener { _, checkedId ->
            showActive = (checkedId == R.id.rbActive)
            updateList()
        }

        if (currentUser != null) {
            characterRepository?.findByUid(currentUser.uid)?.observe(viewLifecycleOwner) { characters ->
                allCharacters = characters as? List<Character> ?: emptyList()
                updateList()
            }
        }

        lvCharacters.onItemLongClickListener = AdapterView.OnItemLongClickListener { _, _, position, _ ->
            val characterToDelete = lvCharacters.adapter.getItem(position) as Character
            showDeleteDialog(characterToDelete)
            true
        }
    }

    private fun updateList() {
        if (!::lvCharacters.isInitialized) return

        val filteredList = if (showActive) {
            allCharacters.filter { it.alive == true }
        } else {
            allCharacters.filter { it.alive != true }
        }

        lvCharacters.adapter = CharacterListViewAdapter(
            requireContext(),
            filteredList.toMutableList()
        ) { selectedCharacter ->
            if (selectedCharacter.alive == true) {
                tamamochiViewModel?.setCharacter(selectedCharacter)
                findNavController().navigate(R.id.gameMainFragment)
            } else {
                Toast.makeText(context, getString(R.string.toastHistoricCropError), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showDeleteDialog(character: Character) {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.dialogDeleteCropTitle))
            .setMessage(getString(R.string.dialogDeleteCropMessage, character.characterName))
            .setPositiveButton(getString(R.string.dialogDeleteConfirm)) { _, _ ->
                val currentUser = tamamochiViewModel?.currentUser
                currentUser?.uid?.let { uid ->
                    character.characterId?.let { charId ->
                        characterRepository?.deleteCharacter(charId, uid)
                        Toast.makeText(context, getString(R.string.toastCropDeleted), Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton(getString(R.string.txtOverwriteCharacterAlertDialogNegative), null)
            .show()
    }
}