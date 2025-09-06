package com.rsupport.notice.api.controller.model

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.LocalDateTime

data class NoticeCreateRequest(
    @field:NotBlank @field:Size(max = 200)
    val title: String,
    @field:NotBlank
    val content: String,
    val startAt: LocalDateTime,
    val endAt: LocalDateTime? = null,
    val createdBy: String // todo: 나중에는 세션이나 토큰으로
)
