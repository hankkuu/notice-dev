package com.rsupport.notice.api.controller.model

data class NoticeAttachmentDto(
    val id: Long?,
    val seq: Int,
    val originalFilename: String,
    val url: String?,
    val size: Long,
    val contentType: String?
)
