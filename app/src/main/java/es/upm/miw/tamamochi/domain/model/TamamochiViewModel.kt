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

    // Cambiado a MutableLiveData para evitar que Firebase sobrescriba la selección manual
    val character: MutableLiveData<Character?> = MutableLiveData()

    var characterStatusList: MutableLiveData<MutableList<CharacterStatus>> = MutableLiveData()
    var internalEnvironment: MutableLiveData<Measurement?> = MutableLiveData()
    var externalEvironment: MutableLiveData<ExternalWeather?> = MutableLiveData()

    var currentUser: FirebaseUser? = null

    fun setCharacter(newCharacter: Character) {
        this.character.value = newCharacter
    }


    fun updateCharacterToDB(characterToSave: Character) {
        currentUser?.uid?.let { uid ->
            characterRepository.saveCharacter(characterToSave, uid)
        }
    }

    fun setCharacterStatus(statusList: MutableList<CharacterStatus>) {
        this.characterStatusList.value = statusList
    }

    fun setInternalEnvironment(environment: Measurement) {
        this.internalEnvironment.value = environment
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