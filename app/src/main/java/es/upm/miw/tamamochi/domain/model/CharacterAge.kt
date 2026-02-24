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
            // Protección contra nulos: si no hay fecha, no hay edad
            if (birthDate == null) return NONE

            val now = Date()
            // Usamos la propiedad .time nativa de Kotlin
            val ageHours = (now.time - birthDate.time).toDouble() / 3600000.0

            // Recorremos los valores del enum de forma segura
            for (characterAge in values()) {
                if (ageHours <= characterAge.ageHours) {
                    return characterAge
                }
            }
            return NONE
        }
    }
}