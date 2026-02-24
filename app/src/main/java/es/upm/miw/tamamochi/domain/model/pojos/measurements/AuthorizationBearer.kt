package es.upm.miw.tamamochi.domain.model.pojos.measurements

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class AuthorizationBearer {
    @SerializedName("token")
    @Expose
    var token: String? = null

    @SerializedName("refreshToken")
    @Expose
    var refreshToken: String? = null

    @SerializedName("scope")
    @Expose
    var scope: Any? = null

    /**
     * No args constructor for use in serialization
     *
     */
    constructor()

    /**
     *
     * @param scope
     * @param token
     * @param refreshToken
     */
    constructor(token: String?, refreshToken: String?, scope: Any?) : super() {
        this.token = token
        this.refreshToken = refreshToken
        this.scope = scope
    }
}
