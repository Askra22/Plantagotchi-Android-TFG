package es.upm.miw.tamamochi.domain.repositories

import androidx.lifecycle.MutableLiveData
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import es.upm.miw.tamamochi.domain.model.Character

class CharacterRepository private constructor() {
    private val mFirebaseDatabase: FirebaseDatabase?
    private val mCharacterDatabaseReference: DatabaseReference

    init {
        mFirebaseDatabase = FirebaseDatabase.getInstance()
        mCharacterDatabaseReference = mFirebaseDatabase.getReference().child("characters")
    }

    fun saveCharacter(character: Character, uid: String): Character {
        var characterId = character.characterId
        if (characterId == null) {
            characterId = mCharacterDatabaseReference
                .child(uid)
                .push()
                .getKey()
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
                val dbCharacters: MutableList<Character?> = ArrayList<Character?>()
                for (dataSnapshotItem in dataSnapshot.getChildren()) {
                    dbCharacters.add(dataSnapshotItem.getValue<Character?>(Character::class.java))
                }
                characterList.setValue(dbCharacters)
            }

            override fun onCancelled(databaseError: DatabaseError) {
            }
        })
        return characterList
    }

    fun findByUidAndCharacterId(uid: String, characterId: String?): MutableLiveData<Character?> {
        val character = MutableLiveData<Character?>()
        mCharacterDatabaseReference
            .child(uid)
            .equalTo(characterId, "characterId")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(dataSnapshot: DataSnapshot) {
                    val dbCharacter = dataSnapshot.getValue<Character?>(Character::class.java)
                    character.setValue(dbCharacter)
                }

                override fun onCancelled(databaseError: DatabaseError) {
                }
            })
        return character
    }

    fun findByUidAndAlive(uid: String, alive: Boolean): MutableLiveData<Character?> {
        val character = MutableLiveData<Character?>()
        mCharacterDatabaseReference
            .child(uid)
            .orderByChild("alive")
            .equalTo(alive)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(dataSnapshot: DataSnapshot) {
                    var dbCharacter: Character? = null
                    for (childSnapshot in dataSnapshot.getChildren()) {
                        dbCharacter = childSnapshot.getValue<Character?>(Character::class.java)
                    }
                    character.setValue(dbCharacter)
                }

                override fun onCancelled(databaseError: DatabaseError) {
                }
            })
        return character
    }

    fun findLatestCharacterByUid(uid: String): MutableLiveData<Character?> {
        val character = MutableLiveData<Character?>()
        mCharacterDatabaseReference
            .child(uid)
            .orderByChild("characterBirthDate")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(dataSnapshot: DataSnapshot) {
                    var latestCharacter: Character? = null
                    for (childSnapshot in dataSnapshot.children) {
                        val dbCharacter = childSnapshot.getValue(Character::class.java)

                        if (dbCharacter != null) {
                            val dbDate = dbCharacter.characterBirthDate
                            val latestDate = latestCharacter?.characterBirthDate

                            if (latestCharacter == null || (dbDate != null && latestDate != null && dbDate.after(latestDate))) {
                                latestCharacter = dbCharacter
                            }
                        }
                    }
                    character.setValue(latestCharacter)
                }

                override fun onCancelled(databaseError: DatabaseError) {
                }
            })
        return character
    }
    fun deleteCharacter(characterId: String, uid: String) {
        val databaseReference = com.google.firebase.database.FirebaseDatabase.getInstance()
            .getReference("characters")
            .child(uid)
            .child(characterId)

        databaseReference.removeValue()
    }
    companion object {
        private var _instance: CharacterRepository? = null

        @JvmStatic
        fun getInstance(): CharacterRepository {
            if (_instance == null) {
                _instance = CharacterRepository()
            }
            return _instance!!
        }
    }
}
