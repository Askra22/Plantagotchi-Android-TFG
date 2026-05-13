package es.upm.miw.tamamochi.domain.model

import java.util.Date

enum class CharacterAge(val ageHours: Int, @JvmField val drainMultiplier: Int) {
    EGG(1, 0),
    BABY(72, 2),
    ADULT(240, 1),
    OLD(360, 3),
    DEAD(432, 0),
    NONE(0, 0);

    companion object {
        @JvmStatic
        fun getCharacterAge(birthDate: Date?): CharacterAge {
            if (birthDate == null) return NONE

            val now = Date()
            val ageHours = ((now.time - birthDate.time) * Character.TIME_MULTIPLIER).toDouble() / 3600000.0

            for (characterAge in values()) {
                if (characterAge != NONE && ageHours <= characterAge.ageHours) {
                    return characterAge
                }
            }
            return DEAD
        }
    }
}