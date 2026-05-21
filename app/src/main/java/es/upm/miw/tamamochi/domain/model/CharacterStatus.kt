package es.upm.miw.tamamochi.domain.model

import es.upm.miw.tamamochi.R
import es.upm.miw.tamamochi.domain.model.pojos.measurements.Measurement

enum class CharacterStatus(
    @JvmField val issueStringId: Int,
    @JvmField val resolutionStringId: Int,
    @JvmField val lifeDrainPerMinute: Double,
    @JvmField val actuatorCommand: String
) {
    WARN_COLD(R.string.issueTempTooLow, R.string.resolutionTempTooLow, 0.2, "calefactor_on"),
    WARN_HOT(R.string.issueTempTooHigh, R.string.resolutionTempTooHigh, 0.2, "ventilador_on"),
    WARN_HUMID(R.string.issueHumidityTooHigh, R.string.resolutionHumidityTooHigh, 0.1, "extractor_on"),
    WARN_DRY(R.string.issueHumidityTooLow, R.string.resolutionHumidityTooLow, 0.1, "humidificador_on"),

    // Alertas tempranas añadidas para escalabilidad de daño
    WARN_LIGHT(R.string.issueLightTooBright, R.string.resolutionLightTooBright, 0.2, "bajar_luz"),
    WARN_CO2(R.string.issueCo2TooHigh, R.string.resolutionCo2TooHigh, 0.3, "ventilador_on"),

    CRIT_COLD(R.string.issueTempTooLow, R.string.resolutionTempTooLow, 1.0, "calefactor_on"),
    CRIT_HOT(R.string.issueTempTooHigh, R.string.resolutionTempTooHigh, 1.0, "ventilador_on"),
    CRIT_HUMID(R.string.issueHumidityTooHigh, R.string.resolutionHumidityTooHigh, 0.8, "extractor_on"),
    CRIT_DRY(R.string.issueHumidityTooLow, R.string.resolutionHumidityTooLow, 0.8, "humidificador_on"),
    CRIT_LIGHT(R.string.issueLightTooBright, R.string.resolutionLightTooBright, 0.5, "bajar_luz"),
    CRIT_CO2(R.string.issueCo2TooHigh, R.string.resolutionCo2TooHigh, 1.2, "ventilador_on");

    companion object {
        @JvmStatic
        fun getCharacterStatusList(measurement: Measurement, character: Character?): MutableList<CharacterStatus> {
            val statusList = mutableListOf<CharacterStatus>()

            if (character == null) return statusList

            // 0. Extracción segura de telemetría
            val temp = measurement.temperature?.firstOrNull()?.value?.toDoubleOrNull() ?: 21.0
            val hum = measurement.humidity?.firstOrNull()?.value?.toDoubleOrNull() ?: 50.0
            val light = measurement.light?.firstOrNull()?.value?.toDoubleOrNull() ?: 500.0
            val co2 = measurement.co2?.firstOrNull()?.value?.toDoubleOrNull() ?: 400.0

            // 1. EVALUACIÓN DE TEMPERATURA
            val minTemp = character.minTemp?.toDouble() ?: 18.0
            val maxTemp = character.maxTemp?.toDouble() ?: 25.0
            val warnMinTemp = character.warnMinTemp?.toDouble() ?: (minTemp - 3.0)
            val warnMaxTemp = character.warnMaxTemp?.toDouble() ?: (maxTemp + 3.0)

            if (temp < warnMinTemp) statusList.add(CRIT_COLD)
            else if (temp < minTemp) statusList.add(WARN_COLD)
            else if (temp > warnMaxTemp) statusList.add(CRIT_HOT)
            else if (temp > maxTemp) statusList.add(WARN_HOT)

            // 2. EVALUACIÓN DE HUMEDAD
            val minHum = character.minHumidity?.toDouble() ?: 40.0
            val maxHum = character.maxHumidity?.toDouble() ?: 70.0
            val warnMinHum = character.warnMinHumidity?.toDouble() ?: (minHum - 10.0)
            val warnMaxHum = character.warnMaxHumidity?.toDouble() ?: (maxHum + 10.0)

            if (hum < warnMinHum) statusList.add(CRIT_DRY)
            else if (hum < minHum) statusList.add(WARN_DRY)
            else if (hum > warnMaxHum) statusList.add(CRIT_HUMID)
            else if (hum > maxHum) statusList.add(WARN_HUMID)

            // 3. EVALUACIÓN DE LUZ (Corregido)
            val maxLight = character.maxLight?.toDouble() ?: 1100.0
            val warnMaxLight = character.warnMaxLight?.toDouble() ?: (maxLight + 300.0)

            if (light > warnMaxLight) statusList.add(CRIT_LIGHT)
            else if (light > maxLight) statusList.add(WARN_LIGHT)

            // 4. EVALUACIÓN DE CO2 (Corregido)
            val maxCo2 = character.maxCo2?.toDouble() ?: 1200.0
            val warnMaxCo2 = character.warnMaxCo2?.toDouble() ?: (maxCo2 + 200.0)

            if (co2 > warnMaxCo2) statusList.add(CRIT_CO2)
            else if (co2 > maxCo2) statusList.add(WARN_CO2)

            return statusList
        }
    }
}