package com.rsupport.notice.domain.search

import java.time.LocalDateTime

data class NoticeListDto(
    val id: Long,
    val title: String,
    val hasAttachment: Boolean,
    val createdAt: LocalDateTime?,
    val viewCount: Long,
    val createdBy: String?
)
