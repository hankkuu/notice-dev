package com.rsupport.notice.api.config.error

import com.rsupport.notice.response.ApiResponse
import com.rsupport.notice.response.exception.ErrorCode
import jakarta.validation.ConstraintViolation
import org.springframework.http.HttpStatusCode
import org.springframework.http.ResponseEntity
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Service
import org.springframework.validation.BindingResult
import org.springframework.web.HttpMediaTypeNotSupportedException
import org.springframework.web.HttpRequestMethodNotSupportedException
import java.time.LocalDateTime

@Service
class ErrorAsyncProcessor private constructor() {
    constructor(
        status: HttpStatusCode,
        exception: Exception,
        // response property
        code: String,
        message: String,
        // error property
        errors: MutableList<String> = mutableListOf(),
        timestamp: LocalDateTime = LocalDateTime.now(),
        ): this() {
        this.status = status
        this.exception = exception
        this.code = code
        this.message = message
        this.errors = errors
        this.timestamp = timestamp
    }

    private lateinit var status: HttpStatusCode
    private lateinit var exception: Exception

    // response property
    private lateinit var code: String
    private lateinit var message: String
    // error property
    private lateinit var errors: MutableList<String>
    private lateinit var timestamp: LocalDateTime

    companion object {
        fun of(errorCode: ErrorCode, exception: Exception): ErrorAsyncProcessor {
            return ErrorAsyncProcessor(
                status = errorCode.httpStatus
                , code = errorCode.code
                , message = exception.localizedMessage ?: ""
                , exception = exception
            )
        }

        fun of(status: HttpStatusCode, code: String, exception: Exception): ErrorAsyncProcessor {
            return ErrorAsyncProcessor(
                status = status
                , code = code
                , message = exception.localizedMessage ?: ""
                , exception = exception
            )
        }

    }

    @Async
    fun handleAlarmMessage(requestUrl: String, message: String, httpMethod: String) {
        if(this.status.is5xxServerError) {
            // todo: 필요하다면 알람을 전송할 수 있다
        }

    }

    fun toResponseEntity(): ResponseEntity<Any> {
        return ResponseEntity
            .status(this.status)
            .body(this.toResponse())
    }

    fun toResponse(): ApiResponse<Unit> {
        val message = if(errors.isNotEmpty()) errors.joinToString("  ,  ") else exception.localizedMessage
        return ApiResponse.error(this.code, message)
    }

    fun addErrors(bindingResult: BindingResult) {
        for(error in bindingResult.fieldErrors) {
            this.errors.add("${error.field} : ${error.defaultMessage}")
        }
        for(error in bindingResult.globalErrors) {
            this.errors.add("${error.objectName} : ${error.defaultMessage}")
        }
    }

    fun addErrors(constraintViolation: Set<ConstraintViolation<*>>) {
        for(violation in constraintViolation) {
            this.errors.add("${violation.rootBeanClass.name}.${violation.propertyPath}:${violation.message}")
        }
    }

    fun addErrors(ex: HttpRequestMethodNotSupportedException) {
        for(supportedHttpMethod in ex.supportedHttpMethods!!) {
            this.errors.add("${ex.method} method is not supported for this request. Supported methods are $supportedHttpMethod")
        }
    }

    fun addErrors(ex: HttpMediaTypeNotSupportedException) {
        for(type in ex.supportedMediaTypes) {
            this.errors.add("${ex.contentType} media type is not supported. Supported media types are $type")
        }
    }



}