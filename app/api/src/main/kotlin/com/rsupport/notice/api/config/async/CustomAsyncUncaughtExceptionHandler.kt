package com.rsupport.notice.api.config.async

import com.rsupport.notice.util.log.logger
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler
import java.lang.reflect.Method

class CustomAsyncUncaughtExceptionHandler : AsyncUncaughtExceptionHandler {
    override fun handleUncaughtException(ex: Throwable, method: Method, vararg params: Any) {
        logger().error("Async method: ${method.name} Exception message: ${ex.message}, params: $params", ex)
        // todo: 알람 발송도 할 수 있다
    }

}