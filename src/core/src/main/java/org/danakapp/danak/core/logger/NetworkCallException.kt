package org.danakapp.danak.core.logger

import java.io.IOException

class NetworkCallException(
    cause: Throwable,
    val requestDetails: String,
    val responseCode: Int? = null,
    val responseMessage: String? = null
) : IOException(cause)