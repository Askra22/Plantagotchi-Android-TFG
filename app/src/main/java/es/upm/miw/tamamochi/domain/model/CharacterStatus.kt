package es.upm.miw.tamamochi.domain.model

import es.upm.miw.tamamochi.R
import es.upm.miw.tamamochi.domain.model.pojos.measurements.Measurement

enum class CharacterStatus(
    @JvmField val issueStringId: Int,
    @JvmField val resolutionStringId: Int,
    @JvmField val lifeDrainPerMinute: Double
) {
    COLD(R.string.issueTempTooLow, R.string.resolutionTempTooLow, 1.0),
    HOT(R.string.issueTempTooHigh, R.string.resolutionTempTooHigh, 1.0),
    HUMID(R.string.issueHumidityTooHigh, R.string.resolutionHumidityTooHigh, 0.1),
    DRY(R.string.issueHumidityTooLow, R.string.resolutionHumidityTooLow, 0.1),
    BRIGHT_LIGHT(R.string.issueLightTooBright, R.string.resolutionLightTooBright, 0.5),
    HIGH_CO2(R.string.issueCo2TooHigh, R.string.resolutionCo2TooHigh, 1.2);

    companion object {
        /* https://organosdepalencia.com/biblioteca/articulo/read/76694-cual-es-la-temperatura-minima-recomendada-por-la-oms */
        const val COLD_THRESHOLD: Double = 18.0
        const val HOT_THRESHOLD: Double = 24.0

        /* https://www.endesa.com/es/blog/blog-de-endesa/consejos-de-ahorro/humedad-ideal-casa */
        const val HUMID_THRESHOLD: Double = 50.0
        const val DRY_THRESHOLD: Double = 30.0

        /* https://www.thoughtco.com/lighting-levels-by-room-1206643 */
        const val BRIGHT_LIGHT_THRESHOLD: Double = 1100.0

        /* https://www.solerpalau.com/es-es/blog/efectos-co2/ */
        const val HIGH_CO2_THRESHOLD: Double = 1200.0

        @JvmStatic
        fun getCharacterStatusList(measurement: Measurement): MutableList<CharacterStatus> {
            // Inicializamos una lista mutable limpia y sin genéricos nulables
            val characterStatusList = mutableListOf<CharacterStatus>()

            // 1. Extracción 100% segura.
            // Si cualquier paso falla (?.) o el número no es válido (toDoubleOrNull),
            // aplicamos el Operador Elvis (?:) para asignar un valor intermedio "perfecto" que no drene vida.
            val temp = measurement.temperature?.firstOrNull()?.value?.toDoubleOrNull() ?: 21.0
            val hum = measurement.humidity?.firstOrNull()?.value?.toDoubleOrNull() ?: 40.0
            val light = measurement.light?.firstOrNull()?.value?.toDoubleOrNull() ?: 500.0
            val co2 = measurement.co2?.firstOrNull()?.value?.toDoubleOrNull() ?: 400.0

            // 2. Evaluamos las condiciones
            if (temp < COLD_THRESHOLD) {
                characterStatusList.add(COLD)
            } else if (temp > HOT_THRESHOLD) {
                characterStatusList.add(HOT)
            }

            if (hum < DRY_THRESHOLD) {
                characterStatusList.add(DRY)
            } else if (hum > HUMID_THRESHOLD) {
                characterStatusList.add(HUMID)
            }

            if (light > BRIGHT_LIGHT_THRESHOLD) {
                characterStatusList.add(BRIGHT_LIGHT)
            }

            if (co2 > HIGH_CO2_THRESHOLD) {
                characterStatusList.add(HIGH_CO2)
            }

            return characterStatusList
        }
    }
}