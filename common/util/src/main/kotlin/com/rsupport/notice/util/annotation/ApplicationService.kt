package com.rsupport.notice.util.annotation

import org.springframework.core.annotation.AliasFor
import org.springframework.stereotype.Service
import org.springframework.validation.annotation.Validated

/**
 * 사용자 유스케이스에 대한 전용 애플리케이션 서비스 애노테이션이다.
 */
@Validated
@Service
@Target(AnnotationTarget.TYPE, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class ApplicationService(
    @get:AliasFor(annotation = Service::class, attribute = "value")
    val value: String = ""
)
