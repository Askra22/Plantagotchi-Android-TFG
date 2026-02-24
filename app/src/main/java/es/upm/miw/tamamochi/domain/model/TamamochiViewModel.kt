package es.upm.miw.tamamochi.domain.model

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseUser
import es.upm.miw.tamamochi.domain.model.pojos.measurements.Measurement
import es.upm.miw.tamamochi.domain.model.pojos.weather.ExternalWeather
import es.upm.miw.tamamochi.domain.repositories.CharacterRepository
import java.io.Serializable

class TamamochiViewModel private constructor() : ViewModel(), Serializable {

    private var characterRepository: CharacterRepository = CharacterRepository.getInstance()

    var character: MutableLiveData<Character?> = MutableLiveData()
    var characterStatusList: MutableLiveData<MutableList<CharacterStatus>> = MutableLiveData()
    var internalEnvironment: MutableLiveData<Measurement?> = MutableLiveData()
    var externalEvironment: MutableLiveData<ExternalWeather?> = MutableLiveData()

    var currentUser: FirebaseUser? = null
        set(value) {
            field = value
            if (value != null) {
                character = characterRepository.findLatestCharacterByUid(value.uid)
            }
        }

    fun setCharacter(character: Character) {
        this.character.value = character
        currentUser?.uid?.let { uid ->
            characterRepository.saveCharacter(character, uid)
        }
    }

    fun setCharacterStatus(statusList: MutableList<CharacterStatus>) {
        this.characterStatusList.value = statusList
    }

    fun setInternalEnvironment(environment: Measurement) {
        this.internalEnvironment.value = environment
        this.characterStatusList.value = CharacterStatus.getCharacterStatusList(environment)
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