package es.upm.miw.tamamochi.domain.model.pojos.measurements

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class Temperature(
    @SerializedName("ts")
    @Expose
    var ts: Long? = null,

    @SerializedName("value")
    @Expose
    var value: String? = null
)