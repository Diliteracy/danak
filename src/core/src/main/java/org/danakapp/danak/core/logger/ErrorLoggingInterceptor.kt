package org.danakapp.danak.core.logger

import okhttp3.Interceptor
import okhttp3.Response
import retrofit2.HttpException
import java.io.IOException

class ErrorLoggingInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        try {
            val response = chain.proceed(request)

            if (!response.isSuccessful) {
                val requestDetails = request.toString()
                val responseCode = response.code
                val responseMessage = response.message
                throw NetworkCallException(
                    cause = IOException("Response error: $responseCode $responseMessage"),
                    requestDetails = requestDetails,
                    responseCode = responseCode,
                    responseMessage = responseMessage
                )
            }

            return response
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
            if (e is NetworkCallException) {
                throw e
            }
            val requestDetails = request.toString()
            throw NetworkCallException(cause = e, requestDetails = requestDetails)
        }
    }
}