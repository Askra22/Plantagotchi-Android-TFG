package es.upm.miw.tamamochi.domain.model

import java.util.Date

class Character {
    var characterId: String? = null
    var characterType: CharacterType? = null
    var characterName: String? = null
    var characterBirthDate: Date? = null
    var alive: Boolean? = null
    var life: Int? = null

    constructor()

    constructor(characterType: CharacterType?, characterName: String?, characterBirthDate: Date?) {
        this.characterType = characterType
        this.characterName = characterName
        this.characterBirthDate = characterBirthDate
        this.alive = true
        this.life = 100
    }

    val characterAgeDays: Int
        get() {
            val birthTime = characterBirthDate?.time ?: return 0
            val nowTime = Date().time
            return ((nowTime - birthTime) / (1000 * 60 * 60 * 24)).toInt()
        }

    override fun toString(): String {
        return "Character{characterId='$characterId', characterType=$characterType, characterName='$characterName', characterBirthDate=$characterBirthDate, alive=$alive, life=$life}"
    }
}