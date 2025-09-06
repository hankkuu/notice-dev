package com.rsupport.notice.response.exception

import org.springframework.http.HttpStatus

enum class ErrorCode(
    val httpStatus: HttpStatus,
    val code: String
) {
    /* 400 BAD_REQUEST */
    BAD_REQUEST(HttpStatus.BAD_REQUEST, "BadRequest"),
    VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "ValidationError"),
    ILLEGAL_STATUS(HttpStatus.BAD_REQUEST, "StatusError"),
    INVALID_PARAMETER(HttpStatus.BAD_REQUEST, "InvalidParameter"),

    /* 401 UNAUTHORIZED */
    INVALID_ACCESS_TOKEN(HttpStatus.UNAUTHORIZED, "MissingAccessToken"),
    UNAUTHORIZED_ERROR(HttpStatus.UNAUTHORIZED, "UnauthorizedError"),

    /* 403 FORBIDDEN */
    FORBIDDEN(HttpStatus.FORBIDDEN, "Forbidden"),

    /* 404 NOT_FOUND : Resource 를 찾을 수 없음 */
    RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND, "ResourceNotFound"),

    /* 409 CONFLICT : Resource 가 이미 존재 하는 경우  */
    DUPLICATE_EXCEPTION(HttpStatus.CONFLICT, "DuplicateException"),

    /* 500 INTERNAL_SERVER_ERROR : 내부 서버 에러 */
    ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "InternalServerError"),

}

