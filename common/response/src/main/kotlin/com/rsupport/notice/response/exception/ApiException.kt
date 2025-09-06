package com.rsupport.notice.response.exception

import org.springframework.http.HttpStatusCode

data class ApiException(
    val httpStatus: HttpStatusCode,
    override val message: String
): RuntimeException(message)

