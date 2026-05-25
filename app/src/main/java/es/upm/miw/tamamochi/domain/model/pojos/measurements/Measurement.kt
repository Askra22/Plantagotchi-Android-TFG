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

    // NUEVOS SENSORES
    @SerializedName("ph")
    @Expose
    var ph: MutableList<Ph?>? = null

    @SerializedName("n")
    @Expose
    var n: MutableList<N?>? = null

    @SerializedName("p")
    @Expose
    var p: MutableList<P?>? = null

    @SerializedName("k")
    @Expose
    var k: MutableList<K?>? = null

    constructor()

    constructor(
        co2: MutableList<Co2?>?,
        humidity: MutableList<Humidity?>?,
        light: MutableList<Light?>?,
        soilTemp1: MutableList<SoilTemp1?>?,
        soilTemp2: MutableList<SoilTemp2?>?,
        temperature: MutableList<Temperature?>?,
        ph: MutableList<Ph?>?,
        n: MutableList<N?>?,
        p: MutableList<P?>?,
        k: MutableList<K?>?
    ) : super() {
        this.co2 = co2
        this.humidity = humidity
        this.light = light
        this.soilTemp1 = soilTemp1
        this.soilTemp2 = soilTemp2
        this.temperature = temperature
        this.ph = ph
        this.n = n
        this.p = p
        this.k = k
    }

    override fun toString(): String {
        return "Measurement{" +
                "co2=" + co2 +
                ", humidity=" + humidity +
                ", light=" + light +
                ", soilTemp1=" + soilTemp1 +
                ", soilTemp2=" + soilTemp2 +
                ", temperature=" + temperature +
                ", ph=" + ph +
                ", n=" + n +
                ", p=" + p +
                ", k=" + k +
                '}'
    }
}