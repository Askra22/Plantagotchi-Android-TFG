package es.upm.miw.tamamochi.domain.model.pojos.measurements

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class AuthorizationBearer(
    @SerializedName("token")
    @Expose
    var token: String? = null,

    @SerializedName("refreshToken")
    @Expose
    var refreshToken: String? = null,

    @SerializedName("scope")
    @Expose
    var scope: Any? = null
)