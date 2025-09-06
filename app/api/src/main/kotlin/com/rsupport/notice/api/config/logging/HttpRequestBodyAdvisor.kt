package com.rsupport.notice.api.config.logging

import org.slf4j.LoggerFactory
import org.springframework.core.MethodParameter
import org.springframework.http.HttpInputMessage
import org.springframework.http.converter.HttpMessageConverter
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.context.request.RequestContextHolder
import org.springframework.web.context.request.ServletRequestAttributes
import org.springframework.web.servlet.mvc.method.annotation.RequestBodyAdvice
import java.lang.reflect.Type

@RestControllerAdvice
class HttpRequestBodyAdvisor : RequestBodyAdvice {
    private val logger = LoggerFactory.getLogger(this.javaClass)

    companion object {
        // 헬스 체크 URI 목록
        private val healthCheckUris = setOf("/health", "/actuator/health")
    }

    override fun supports(
        methodParameter: MethodParameter,
        targetType: Type,
        converterType: Class<out HttpMessageConverter<*>>
    ): Boolean {
        return true
    }

    override fun beforeBodyRead(
        inputMessage: HttpInputMessage,
        parameter: MethodParameter,
        targetType: Type,
        converterType: Class<out HttpMessageConverter<*>>
    ): HttpInputMessage {
        logger.info("HttpRequestBodyAdvisor beforeBodyRead - ${inputMessage.body}")
        return inputMessage
    }

    override fun afterBodyRead(
        body: Any,
        inputMessage: HttpInputMessage,
        parameter: MethodParameter,
        targetType: Type,
        converterType: Class<out HttpMessageConverter<*>>
    ): Any {
        logger.info("HttpRequestBodyAdvisor afterBodyRead - $body")
        return body
    }

    override fun handleEmptyBody(
        body: Any?,
        inputMessage: HttpInputMessage,
        parameter: MethodParameter,
        targetType: Type,
        converterType: Class<out HttpMessageConverter<*>>
    ): Any? {
        // URI 확인: 현재 요청을 가져온다
        (RequestContextHolder.getRequestAttributes() as? ServletRequestAttributes)
            ?.request
            ?.requestURI
            ?.takeUnless { it in healthCheckUris }
            ?.let {
                logger.info("HttpRequestBodyAdvisor handleEmptyBody - $body | parameter - $parameter")
            }
        return body
    }
}