package com.rsupport.notice.api

import com.rsupport.notice.Constant.APPLICATION_BASE_PACKAGE
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication(scanBasePackages = [APPLICATION_BASE_PACKAGE])
class ApiApplication

fun main(args: Array<String>) {
    runApplication<ApiApplication>(*args)
}
