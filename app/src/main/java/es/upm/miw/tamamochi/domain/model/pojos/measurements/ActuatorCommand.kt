package es.upm.miw.tamamochi.domain.model.pojos.measurements

data class ActuatorCommand(
    var balda: String,
    var actuador: String,
    var valor: Float? = null,
    var nombre_cultivo: String? = null
)