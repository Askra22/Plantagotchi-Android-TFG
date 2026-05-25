package es.upm.miw.tamamochi.domain.model

import java.util.Date

data class Character(
    var characterId: String? = null,
    var characterType: CharacterType? = null,
    var characterName: String? = null,
    var characterBirthDate: Date? = null,
    var alive: Boolean? = true,
    var life: Int? = 100,
    var baldaId: String? = null,
    var minTemp: Float? = null,
    var maxTemp: Float? = null,
    var warnMinTemp: Float? = null,
    var warnMaxTemp: Float? = null,
    var minPh: Float? = null,
    var maxPh: Float? = null,
    var warnMinPh: Float? = null,
    var warnMaxPh: Float? = null,
    var minHumidity: Float? = null,
    var maxHumidity: Float? = null,
    var warnMinHumidity: Float? = null,
    var warnMaxHumidity: Float? = null,
    var minLight: Float? = null,
    var maxLight: Float? = null,
    var warnMinLight: Float? = null,
    var warnMaxLight: Float? = null,
    var minCo2: Float? = null,
    var maxCo2: Float? = null,
    var warnMinCo2: Float? = null,
    var warnMaxCo2: Float? = null,
    var minN: Float? = null,
    var maxN: Float? = null,
    var minP: Float? = null,
    var maxP: Float? = null,
    var minK: Float? = null,
    var maxK: Float? = null
) {

    constructor(
        characterType: CharacterType?,
        characterName: String?,
        characterBirthDate: Date?,
        baldaId: String?,
        minTemp: Float?, maxTemp: Float?, warnMinTemp: Float?, warnMaxTemp: Float?,
        minPh: Float?, maxPh: Float?, warnMinPh: Float?, warnMaxPh: Float?,
        minHumidity: Float?, maxHumidity: Float?, warnMinHumidity: Float?, warnMaxHumidity: Float?,
        minLight: Float?, maxLight: Float?, warnMinLight: Float?, warnMaxLight: Float?,
        minCo2: Float?, maxCo2: Float?, warnMinCo2: Float?, warnMaxCo2: Float?,
        minN: Float?, maxN: Float?,
        minP: Float?, maxP: Float?,
        minK: Float?, maxK: Float?
    ) : this(
        characterType = characterType,
        characterName = characterName,
        characterBirthDate = characterBirthDate,
        baldaId = baldaId,
        alive = true,
        life = 100,
        minTemp = minTemp, maxTemp = maxTemp, warnMinTemp = warnMinTemp, warnMaxTemp = warnMaxTemp,
        minPh = minPh, maxPh = maxPh, warnMinPh = warnMinPh, warnMaxPh = warnMaxPh,
        minHumidity = minHumidity, maxHumidity = maxHumidity, warnMinHumidity = warnMinHumidity, warnMaxHumidity = warnMaxHumidity,
        minLight = minLight, maxLight = maxLight, warnMinLight = warnMinLight, warnMaxLight = warnMaxLight,
        minCo2 = minCo2, maxCo2 = maxCo2, warnMinCo2 = warnMinCo2, warnMaxCo2 = warnMaxCo2,
        minN = minN, maxN = maxN,
        minP = minP, maxP = maxP,
        minK = minK, maxK = maxK
    )

    val characterAgeDays: Int
        get() {
            val birthTime = characterBirthDate?.time ?: return 0
            val nowTime = Date().time
            return (((nowTime - birthTime) * TIME_MULTIPLIER) / (1000 * 60 * 60 * 24)).toInt()
        }

    override fun toString(): String {
        return "Character{name='$characterName', Balda='$baldaId', Temp=${minTemp}/${maxTemp}}"
    }

    companion object {
        private var internalMultiplier: Long = 9L

        fun setTimeMultiplier(value: Long) {
            internalMultiplier = value
        }

        val TIME_MULTIPLIER: Long
            get() = internalMultiplier
    }
}