package com.rsupport.notice.api.config.web

import org.springframework.data.domain.PageRequest
import org.springframework.data.web.PageableHandlerMethodArgumentResolver
import org.springframework.stereotype.Component
import org.springframework.web.method.support.HandlerMethodArgumentResolver
import org.springframework.web.servlet.config.annotation.AsyncSupportConfigurer
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

@Component
class WebConfig: WebMvcConfigurer {

    override fun configureAsyncSupport(configurer: AsyncSupportConfigurer) {
        configurer.setDefaultTimeout(30_000) // 타임아웃을 30초로 설정
    }

    override fun addArgumentResolvers(resolvers: MutableList<HandlerMethodArgumentResolver>) {
        val resolver = PageableHandlerMethodArgumentResolver()
        resolver.setMaxPageSize(250)                         // 최대 페이지 크기 제한
        resolver.setOneIndexedParameters(true)               // page=1 부터 시작하도록
        resolver.setFallbackPageable(PageRequest.of(0, 10))  // 기본값 설정

        // 전역 기본 pageable 설정
        resolver.setFallbackPageable(
            PageRequest.of(0, 20)
        )
        // 페이지 번호 1부터 시작하도록 설정 (기본은 0부터 시작)
        resolver.setOneIndexedParameters(true)

        resolvers.add(resolver)
    }
}
