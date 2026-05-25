package es.upm.miw.tamamochi.domain.repositories

import androidx.lifecycle.MutableLiveData
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import es.upm.miw.tamamochi.domain.model.Character

class CharacterRepository private constructor() {
    private val mFirebaseDatabase: FirebaseDatabase = FirebaseDatabase.getInstance()
    private val mCharacterDatabaseReference: DatabaseReference = mFirebaseDatabase.reference.child("characters")

    fun saveCharacter(character: Character, uid: String): Character {
        var characterId = character.characterId
        if (characterId == null) {
            characterId = mCharacterDatabaseReference
                .child(uid)
                .push()
                .key
        }
        checkNotNull(characterId)
        character.characterId = characterId
        mCharacterDatabaseReference
            .child(uid)
            .child(characterId)
            .setValue(character)
        return character
    }

    fun findByUid(uid: String): MutableLiveData<MutableList<Character?>?> {
        val characterList = MutableLiveData<MutableList<Character?>?>()
        mCharacterDatabaseReference.child(uid).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(dataSnapshot: DataSnapshot) {
                val dbCharacters: MutableList<Character?> = mutableListOf()
                for (dataSnapshotItem in dataSnapshot.children) {
                    dbCharacters.add(dataSnapshotItem.getValue(Character::class.java))
                }
                characterList.value = dbCharacters
            }

            override fun onCancelled(databaseError: DatabaseError) {
            }
        })
        return characterList
    }
    fun deleteCharacter(characterId: String, uid: String) {
        mCharacterDatabaseReference
            .child(uid)
            .child(characterId)
            .removeValue()
    }

    companion object {
        private var _instance: CharacterRepository? = null

        @JvmStatic
        fun getInstance(): CharacterRepository {
            return _instance ?: CharacterRepository().also { _instance = it }
        }
    }
}