package com.rsupport.notice.response.exception

open class BusinessException : RuntimeException {
    constructor(error: ErrorCode) : super(error.code) {
        this.error = error
    }

    constructor(error: ErrorCode, message: String) : super(message) {
        this.error = error
    }

    constructor(error: ErrorCode, message: String, cause: Throwable) : super(message, cause) {
        this.error = error
    }

    constructor(error: ErrorCode, cause: Throwable) : super(error.code, cause) {
        this.error = error
    }

    val error: ErrorCode
}
