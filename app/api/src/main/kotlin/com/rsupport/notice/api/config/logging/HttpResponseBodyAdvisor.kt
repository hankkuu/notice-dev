package com.rsupport.notice.api.config.logging

import org.slf4j.LoggerFactory
import org.springframework.core.MethodParameter
import org.springframework.http.MediaType
import org.springframework.http.converter.HttpMessageConverter
import org.springframework.http.server.ServerHttpRequest
import org.springframework.http.server.ServerHttpResponse
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice


@RestControllerAdvice
class HttpResponseBodyAdvisor<T>(
    private val ignoreResponse: IgnoreResponse
): ResponseBodyAdvice<T> {
    private val logger = LoggerFactory.getLogger(this.javaClass)

    override fun supports(returnType: MethodParameter, converterType: Class<out HttpMessageConverter<*>>): Boolean {
        return true
    }

    override fun beforeBodyWrite(
        body: T?,
        returnType: MethodParameter,
        selectedContentType: MediaType,
        selectedConverterType: Class<out HttpMessageConverter<*>>,
        request: ServerHttpRequest,
        response: ServerHttpResponse
    ): T? {

        if(!ignoreResponse.uriPaths.contains( request.uri.path) ) {
            body?.let { logger.info("HttpResponseBodyAdvisor beforeBodyWrite $body") }
        }

        return body
    }

}
