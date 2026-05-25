package es.upm.miw.tamamochi.domain.model.pojos.measurements

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class Sensors(
    @SerializedName("co2")
    @Expose
    var co2: MutableList<Co2?>? = null,

    @SerializedName("humidity")
    @Expose
    var humidity: MutableList<Humidity?>? = null,

    @SerializedName("light")
    @Expose
    var light: MutableList<Light?>? = null,

    @SerializedName("soilTemp1")
    @Expose
    var soilTemp1: MutableList<SoilTemp1?>? = null,

    @SerializedName("soilTemp2")
    @Expose
    var soilTemp2: MutableList<SoilTemp2?>? = null,

    @SerializedName("temperature")
    @Expose
    var temperature: MutableList<Temperature?>? = null
)