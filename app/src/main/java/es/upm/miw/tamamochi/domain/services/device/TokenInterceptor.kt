package es.upm.miw.tamamochi.domain.services.device

import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException

class TokenInterceptor(TOKEN: String?) : Interceptor {
    private var TOKEN: String? = ""

    init {
        this.TOKEN = TOKEN
    }

    @Throws(IOException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        val newRequest = chain.request().newBuilder()
            .header("Accept", "application/json")
            .header("Content-Type", "application/json")
            .header("Authorization", "Bearer " + TOKEN)
            .build()

        return chain.proceed(newRequest)
    }
}