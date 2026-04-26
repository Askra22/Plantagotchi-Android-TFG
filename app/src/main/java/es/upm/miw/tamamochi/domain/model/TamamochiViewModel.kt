package es.upm.miw.tamamochi.domain.model

import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseUser
import es.upm.miw.tamamochi.domain.model.pojos.measurements.Measurement
import es.upm.miw.tamamochi.domain.model.pojos.weather.ExternalWeather
import es.upm.miw.tamamochi.domain.repositories.CharacterRepository
import java.io.Serializable

class TamamochiViewModel private constructor() : ViewModel(), Serializable {

    private var characterRepository: CharacterRepository = CharacterRepository.getInstance()

    val character: MediatorLiveData<Character?> = MediatorLiveData()

    var characterStatusList: MutableLiveData<MutableList<CharacterStatus>> = MutableLiveData()
    var internalEnvironment: MutableLiveData<Measurement?> = MutableLiveData()
    var externalEvironment: MutableLiveData<ExternalWeather?> = MutableLiveData()

    var currentUser: FirebaseUser? = null
        set(value) {
            field = value
            if (value != null) {
                // 2. Conectamos la BD a nuestro embudo sin romper la referencia
                val repoLiveData = characterRepository.findByUidAndAlive(value.uid, true)
                character.addSource(repoLiveData) { activeCharacter ->
                    character.value = activeCharacter
                }
            }
        }

    fun setCharacter(newCharacter: Character) {
        this.character.value = newCharacter
        currentUser?.uid?.let { uid ->
            characterRepository.saveCharacter(newCharacter, uid)
        }
    }

    fun setCharacterStatus(statusList: MutableList<CharacterStatus>) {
        this.characterStatusList.value = statusList
    }

    fun setInternalEnvironment(environment: Measurement) {
        this.internalEnvironment.value = environment
        this.characterStatusList.value = CharacterStatus.getCharacterStatusList(environment, character.value)
    }

    fun setExternalEvironment(externalWeather: ExternalWeather?) {
        this.externalEvironment.value = externalWeather
    }

    companion object {
        private var instance: TamamochiViewModel? = null

        @JvmStatic
        fun getInstance(): TamamochiViewModel {
            if (instance == null) {
                instance = TamamochiViewModel()
            }
            return instance!!
        }
    }
}