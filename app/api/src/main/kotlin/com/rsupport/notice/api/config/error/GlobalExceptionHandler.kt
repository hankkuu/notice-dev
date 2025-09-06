package com.rsupport.notice.api.config.error

import com.rsupport.notice.response.exception.ApiException
import com.rsupport.notice.response.exception.BusinessException
import com.rsupport.notice.response.exception.ErrorCode
import com.rsupport.notice.util.log.logger
import jakarta.servlet.http.HttpServletRequest
import jakarta.validation.ConstraintViolationException
import org.springframework.beans.ConversionNotSupportedException
import org.springframework.beans.TypeMismatchException
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.http.converter.HttpMessageNotWritableException
import org.springframework.web.HttpMediaTypeNotSupportedException
import org.springframework.web.HttpRequestMethodNotSupportedException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.MissingPathVariableException
import org.springframework.web.bind.MissingServletRequestParameterException
import org.springframework.web.bind.ServletRequestBindingException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.context.request.WebRequest
import org.springframework.web.context.request.async.AsyncRequestTimeoutException
import org.springframework.web.multipart.support.MissingServletRequestPartException
import org.springframework.web.servlet.NoHandlerFoundException
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler

@RestControllerAdvice
class GlobalExceptionHandler: ResponseEntityExceptionHandler() {

    private fun logging(message: String?, ex: Exception) {
        logger.error(message ?: "알 수 없는 에러", ex)
    }

    @ExceptionHandler(ApiException::class)
    fun handleApiException(ex: ApiException, request: HttpServletRequest): ResponseEntity<Any> {
        logging(ex.localizedMessage, ex)

        val error = ErrorAsyncProcessor.of(ex.httpStatus, "APIError", ex)
        error.handleAlarmMessage(request.requestURL.toString(), ex.message, request.method)

        return error.toResponseEntity()
    }

    @ExceptionHandler(BusinessException::class)
    fun handleBusinessException(
        ex: BusinessException, request: HttpServletRequest,
    ): ResponseEntity<Any> {
        logging(ex.localizedMessage, ex)

        val error = ErrorAsyncProcessor.of(ex.error, ex)
        error.handleAlarmMessage(request.requestURL.toString(), ex.message.orEmpty(), request.method)

        return error.toResponseEntity()
    }

    @ExceptionHandler(Exception::class)
    fun handleExceptionInternal(
        ex: Exception, request: HttpServletRequest,
    ): ResponseEntity<Any> {
        logging(ex.localizedMessage, ex)

        val error = ErrorAsyncProcessor.of(HttpStatus.INTERNAL_SERVER_ERROR, "Error", ex)
        error.handleAlarmMessage(request.requestURL.toString(), ex.message.orEmpty(), request.method)

        return error.toResponseEntity()
    }

    @ExceptionHandler(NullPointerException::class)
    fun handleNullPointExceptionInternal(
        ex: NullPointerException, request: HttpServletRequest
    ): ResponseEntity<Any> {
        logging(ex.localizedMessage, ex)

        val error = ErrorAsyncProcessor.of(HttpStatus.INTERNAL_SERVER_ERROR, "NullPointerError", ex)
        error.handleAlarmMessage(request.requestURL.toString(), ex.message.orEmpty(), request.method)

        return error.toResponseEntity()
    }

    @ExceptionHandler(IllegalArgumentException::class, IllegalStateException::class)
    fun handleBadRequestException(ex: RuntimeException, request: HttpServletRequest): ResponseEntity<Any> {
        logging(ex.localizedMessage, ex)
        val error = ErrorAsyncProcessor.of(HttpStatus.BAD_REQUEST, "BadRequest", ex)
        return error.toResponseEntity()
    }

    @ExceptionHandler(ConstraintViolationException::class)
    fun handleConstraintViolation(ex: ConstraintViolationException, request: HttpServletRequest): ResponseEntity<Any> {
        logging(ex.localizedMessage, ex)
        val error = ErrorAsyncProcessor.of(HttpStatus.BAD_REQUEST, "BadRequest", ex)
        error.addErrors(ex.constraintViolations)
        return error.toResponseEntity()
    }

    /**
     * description: 요청 경로는 있으나 지원하지 않는 Method 인 경우 발생
     * status: 405 - Method Not Allowed
     * */
    override fun handleHttpRequestMethodNotSupported(
        ex: HttpRequestMethodNotSupportedException,
        headers: HttpHeaders,
        status: HttpStatusCode,
        request: WebRequest,
    ): ResponseEntity<Any>? {
        logging(ex.localizedMessage, ex)
        headers.allow = ex.supportedHttpMethods!!
        val error = ErrorAsyncProcessor.of(status, "MethodNotAllowed", ex)
        error.addErrors(ex)
        return error.toResponseEntity()
    }

    /**
     * description: 요청의 Content Type 을 핸들러가 지원하지 않는 경우 발생
     * status: 415 - Unsupported Media Type
     * */
    override fun handleHttpMediaTypeNotSupported(
        ex: HttpMediaTypeNotSupportedException,
        headers: HttpHeaders,
        status: HttpStatusCode,
        request: WebRequest,
    ): ResponseEntity<Any>? {
        logging(ex.localizedMessage, ex)
        val error = ErrorAsyncProcessor.of(status, "Unsupported", ex)
        error.addErrors(ex)
        return error.toResponseEntity()
    }

//    /**
//     * description: 핸들러가 Client 가 요청한 Type 으로 응답을 내려줄 수 없는 경우 발생
//     * status: 406 - Not Acceptable
//     * */
//    override fun handleHttpMediaTypeNotAcceptable(
//        ex: HttpMediaTypeNotAcceptableException, headers: HttpHeaders, status: HttpStatus, request: WebRequest
//    ): ResponseEntity<Any> {
//        logger.error("message", ex)
//        val error = ErrorResponse.of(status, "NotAcceptable", ex)
//        return error.toResponseEntity()
//    }

    /**
     * description: 핸들러가 URL 에서 기대한 Path Variable 을 찾지 못한 경우 발생
     * status: 400 - MissingPathVariable
     * */
    override fun handleMissingPathVariable(
        ex: MissingPathVariableException, headers: HttpHeaders, status: HttpStatusCode, request: WebRequest,
    ): ResponseEntity<Any> {
        logging(ex.localizedMessage, ex)

        val error = ErrorAsyncProcessor.of(status, "BadRequest", ex)

        return error.toResponseEntity()
    }

    /**
     * description: 핸들러가 기대한 요청 Parameter 를 찾지 못한 경우 발생
     * status: 400 - Bad Request
     * */
    override fun handleMissingServletRequestParameter(
        ex: MissingServletRequestParameterException, headers: HttpHeaders, status: HttpStatusCode, request: WebRequest,
    ): ResponseEntity<Any> {
        logging(ex.localizedMessage, ex)
        val error = ErrorAsyncProcessor.of(status, "BadRequest", ex)
        return error.toResponseEntity()
    }

    /**
     * description: 복구 불가능한 치명적인 간주할 binding exception Filter 등의 Servlet Resource 에서 던지기 쉽도록 ServletException 을 상속하고 있음
     * status: 400 - Bad Request
     * */
    override fun handleServletRequestBindingException(
        ex: ServletRequestBindingException, headers: HttpHeaders, status: HttpStatusCode, request: WebRequest,
    ): ResponseEntity<Any> {
        logging(ex.localizedMessage, ex)
        val error = ErrorAsyncProcessor.of(status, "BadRequest", ex)
        return error.toResponseEntity()
    }

    /**
     * description: bean property 로 요청 내용을 변경하기 위한 editor 혹은 converter 를 찾지 못한 경우 발생
     * status: 500 - Internal Server Error
     * */
    override fun handleConversionNotSupported(
        ex: ConversionNotSupportedException, headers: HttpHeaders, status: HttpStatusCode, request: WebRequest,
    ): ResponseEntity<Any> {
        logging(ex.localizedMessage, ex)

        val error = ErrorAsyncProcessor.of(status, "Error", ex)
        val data = request.getDescription(false)
        error.handleAlarmMessage(data, ex.localizedMessage, headers.accessControlRequestMethod.toString())
        return error.toResponseEntity()
    }

    /**
     * description: bean property 로 값을 변경할 때, 핸들러가 예상한 class 로 변경할 수 없는 경우 발생
     * status: 400 - Bad Request
     * */
    override fun handleTypeMismatch(
        ex: TypeMismatchException, headers: HttpHeaders, status: HttpStatusCode, request: WebRequest,
    ): ResponseEntity<Any> {
        logging(ex.localizedMessage, ex)
        logger().warn("${ex.value} value for ${ex.propertyName} should be of type ${ex.requiredType}")
        val error = ErrorAsyncProcessor.of(status, "BadRequest", ex)
        return error.toResponseEntity()
    }

    /**
     * description: HttpMessageConverter 에서 발생하며 read 메서드가 실패한 경우 발생
     * status: 400 - Bad Request
     * */
    override fun handleHttpMessageNotReadable(
        ex: HttpMessageNotReadableException, headers: HttpHeaders, status: HttpStatusCode, request: WebRequest,
    ): ResponseEntity<Any> {
        logging(ex.localizedMessage, ex)
//        val cause = ex.cause
//        if (cause != null && cause is InvalidFormatException) {
//            val codeMatch: Matcher = codePattern.matcher(cause.message ?: ex.localizedMessage)
//            val valueMatch: Matcher = valuePattern.matcher(cause.message ?: ex.localizedMessage)
//            if (codeMatch.find() && valueMatch.find()) {
//                val err = BusinessException(ErrorCode.VALIDATION_ERROR, "${cause.value} is not valid value. ${codeMatch.group(1)} should be: [${valueMatch.group(1)}]", ex)
//                return ErrorAsyncProcessor.of(HttpStatus.BAD_REQUEST, err.error.code, err).toResponseEntity()
//            }
//        }
        val error = ErrorAsyncProcessor.of(HttpStatus.BAD_REQUEST, "BadRequest", ex)
        return error.toResponseEntity()
    }

    /**
     * description: HttpMessageConverter 에서 발생하며 write 메서드가 실패한 경우 발생
     * status: 500 - Internal Server Error
     * */
    override fun handleHttpMessageNotWritable(
        ex: HttpMessageNotWritableException, headers: HttpHeaders, status: HttpStatusCode, request: WebRequest,
    ): ResponseEntity<Any> {
        logging(ex.localizedMessage, ex)

        val error = ErrorAsyncProcessor.of(status, "Error", ex)
        val data = request.getDescription(false)
        error.handleAlarmMessage(data, ex.localizedMessage, headers.accessControlAllowMethods.toString())
        return error.toResponseEntity()
    }

    /**
     * description: @Valid 가 붙은 파라미터에 대해 검증 실패시 발생
     * status: 400 - Bad Request
     * */
    override fun handleMethodArgumentNotValid(
        ex: MethodArgumentNotValidException, headers: HttpHeaders, status: HttpStatusCode, request: WebRequest,
    ): ResponseEntity<Any> {
        logging(ex.localizedMessage, ex)
        val error = ErrorAsyncProcessor.of(status, ErrorCode.VALIDATION_ERROR.code, ex)
        error.addErrors(ex.bindingResult)
        return error.toResponseEntity()
    }

    /**
     * description: multipart/form-data 요청의 일부가 손실(can’t be found)되었을 때 발생
     * status: 400 - Bad Request
     * */
    override fun handleMissingServletRequestPart(
        ex: MissingServletRequestPartException, headers: HttpHeaders, status: HttpStatusCode, request: WebRequest,
    ): ResponseEntity<Any> {
        logging(ex.localizedMessage, ex)
        logger().warn("${ex.requestPartName} part is missing")
        val error = ErrorAsyncProcessor.of(status, "BadRequest", ex)
        return error.toResponseEntity()
    }

//    /**
//     * description: @fiend:xxx(NotBlank, NotEmpty ...) @Valid 검증 시 발생 예외
//     * status: 400 - Bad Request
//     */
//    override fun handleBindException(
//        ex: BindException, headers: HttpHeaders, status: HttpStatusCode, request: WebRequest
//    ): ResponseEntity<Any> {
//        logger.error("message", ex)
//        val error = ErrorResponse.of(status, "BadRequest", ex)
//        error.addErrors(ex.bindingResult)
//        return error.toResponseEntity()
//    }

    /**
     * description: Dispatcher Servlet 에서 핸들러를 찾지 못한 경우 기본적으로 404 응답을 내리지만 Dispatcher Servlet 의 throwExceptionIfNoHandlerFound 값이 true 인 경우 해당 예외를 발생
     * status: 404 - Not Found
     * */
    override fun handleNoHandlerFoundException(
        ex: NoHandlerFoundException, headers: HttpHeaders, status: HttpStatusCode, request: WebRequest,
    ): ResponseEntity<Any> {
        logging(ex.localizedMessage, ex)
        val error = ErrorAsyncProcessor.of(status, "UrlNotFound", ex)
        return error.toResponseEntity()
    }

    /**
     * description: 비동기 요청의 응답시간이 초과될 때 발생
     * status: 503 - Service Unavailable
     * */
    override fun handleAsyncRequestTimeoutException(
        ex: AsyncRequestTimeoutException, headers: HttpHeaders, status: HttpStatusCode, request: WebRequest,
    ): ResponseEntity<Any> {
        logging(ex.localizedMessage, ex)

        val error = ErrorAsyncProcessor.of(status, "Unavailable", ex)
        val data = request.getDescription(true)
        error.handleAlarmMessage(data, ex.localizedMessage ?: "message is null", headers.accessControlRequestMethod?.name() ?: "method is null")
        return error.toResponseEntity()
    }
}