package es.upm.miw.tamamochi.domain.model.pojos.measurements

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class Measurement {
    @SerializedName("co2")
    @Expose
    var co2: MutableList<Co2?>? = null

    @SerializedName("humidity")
    @Expose
    var humidity: MutableList<Humidity?>? = null

    @SerializedName("light")
    @Expose
    var light: MutableList<Light?>? = null

    @SerializedName("soilTemp1")
    @Expose
    var soilTemp1: MutableList<SoilTemp1?>? = null

    @SerializedName("soilTemp2")
    @Expose
    var soilTemp2: MutableList<SoilTemp2?>? = null

    @SerializedName("temperature")
    @Expose
    var temperature: MutableList<Temperature?>? = null

    /**
     * No args constructor for use in serialization
     *
     */
    constructor()

    /**
     *
     * @param light
     * @param soilTemp2
     * @param co2
     * @param soilTemp1
     * @param temperature
     * @param humidity
     */
    constructor(
        co2: MutableList<Co2?>?,
        humidity: MutableList<Humidity?>?,
        light: MutableList<Light?>?,
        soilTemp1: MutableList<SoilTemp1?>?,
        soilTemp2: MutableList<SoilTemp2?>?,
        temperature: MutableList<Temperature?>?
    ) : super() {
        this.co2 = co2
        this.humidity = humidity
        this.light = light
        this.soilTemp1 = soilTemp1
        this.soilTemp2 = soilTemp2
        this.temperature = temperature
    }

    override fun toString(): String {
        return "Measurement{" +
                "co2=" + co2 +
                ", humidity=" + humidity +
                ", light=" + light +
                ", soilTemp1=" + soilTemp1 +
                ", soilTemp2=" + soilTemp2 +
                ", temperature=" + temperature +
                '}'
    }
}
