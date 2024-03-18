package org.danakapp.danak.core.logger

import okhttp3.Interceptor
import okhttp3.Response
import retrofit2.HttpException

class ErrorLoggingInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        try {
            return chain.proceed(request)
        } catch (e: HttpException) {
            val requestDetails = request.toString()
            val responseCode = e.code()
            val responseMessage = e.message()
            throw NetworkCallException(
                cause = e,
                requestDetails = requestDetails,
                responseCode = responseCode,
                responseMessage = responseMessage
            )
        } catch (e: Exception) {
            val requestDetails = request.toString()
            throw NetworkCallException(cause = e, requestDetails = requestDetails)
        }
    }
}