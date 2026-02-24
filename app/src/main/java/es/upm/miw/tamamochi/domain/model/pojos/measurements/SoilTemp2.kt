package es.upm.miw.tamamochi.domain.model.pojos.measurements

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class SoilTemp2 {
    @SerializedName("ts")
    @Expose
    var ts: Long? = null

    @SerializedName("value")
    @Expose
    var value: String? = null

    /**
     * No args constructor for use in serialization
     *
     */
    constructor()

    /**
     *
     * @param value
     * @param ts
     */
    constructor(ts: Long?, value: String?) : super() {
        this.ts = ts
        this.value = value
    }

    override fun toString(): String {
        return "SoilTemp2{" +
                "ts=" + ts +
                ", value='" + value + '\'' +
                '}'
    }
}
