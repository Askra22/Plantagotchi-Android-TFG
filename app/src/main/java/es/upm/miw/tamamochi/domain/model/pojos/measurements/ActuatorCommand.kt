package es.upm.miw.tamamochi.domain.model.pojos.measurements

import com.google.gson.annotations.SerializedName

data class ActuatorCommand(
    @SerializedName("balda")
    var balda: String,

    @SerializedName("actuador")
    var actuador: String,

    @SerializedName("valor")
    var valor: Float? = null,

    @SerializedName("nombre_cultivo")
    var nombreCultivo: String? = null
)