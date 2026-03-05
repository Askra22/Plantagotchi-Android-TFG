package es.upm.miw.tamamochi.domain.model

import java.util.Date

class Character {
    var characterId: String? = null
    var characterType: CharacterType? = null
    var characterName: String? = null
    var characterBirthDate: Date? = null
    var alive: Boolean? = null
    var life: Int? = null

    var minTemp: Float? = null
    var maxTemp: Float? = null
    var minPh: Float? = null
    var maxPh: Float? = null
    var minHumidity: Float? = null
    var maxHumidity: Float? = null
    var minLight: Float? = null
    var maxLight: Float? = null
    var minCo2: Float? = null
    var maxCo2: Float? = null
    var minN: Float? = null
    var maxN: Float? = null
    var minP: Float? = null
    var maxP: Float? = null
    var minK: Float? = null
    var maxK: Float? = null

    constructor()

    constructor(
        characterType: CharacterType?,
        characterName: String?,
        characterBirthDate: Date?,
        minTemp: Float?, maxTemp: Float?,
        minPh: Float?, maxPh: Float?,
        minHumidity: Float?, maxHumidity: Float?,
        minLight: Float?, maxLight: Float?,
        minCo2: Float?, maxCo2: Float?,
        minN: Float?, maxN: Float?,
        minP: Float?, maxP: Float?,
        minK: Float?, maxK: Float?
    ) {
        this.characterType = characterType
        this.characterName = characterName
        this.characterBirthDate = characterBirthDate
        this.alive = true
        this.life = 100

        this.minTemp = minTemp
        this.maxTemp = maxTemp
        this.minPh = minPh
        this.maxPh = maxPh
        this.minHumidity = minHumidity
        this.maxHumidity = maxHumidity
        this.minLight = minLight
        this.maxLight = maxLight
        this.minCo2 = minCo2
        this.maxCo2 = maxCo2
        this.minN = minN
        this.maxN = maxN
        this.minP = minP
        this.maxP = maxP
        this.minK = minK
        this.maxK = maxK
    }

    val characterAgeDays: Int
        get() {
            val birthTime = characterBirthDate?.time ?: return 0
            val nowTime = Date().time
            return ((nowTime - birthTime) / (1000 * 60 * 60 * 24)).toInt()
        }

    override fun toString(): String {
        return "Character{name='$characterName', Temp=${minTemp}/${maxTemp}, Hum=${minHumidity}/${maxHumidity}}"
    }
}