package com.rsupport.notice.api.config.logging

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Component

// 기존의 중복 정의 및 @Configuration, @EnableConfigurationProperties, 중첩 클래스 등을 제거하고
// 최상위 프로퍼티 빈 하나로 단순화합니다.
@Component
@ConfigurationProperties(prefix = "ignore-response-body")
data class IgnoreResponse(
    val uriPaths: List<String> = emptyList()
)
