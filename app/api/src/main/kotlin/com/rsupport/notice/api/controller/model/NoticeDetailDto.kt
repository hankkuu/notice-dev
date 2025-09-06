package com.rsupport.notice.api.controller.model

import com.rsupport.notice.domain.Notice
import com.rsupport.notice.domain.NoticeAttachment
import java.time.LocalDateTime


data class NoticeDetailDto(
    val id: Long,
    val title: String,
    val content: String,
    val createdAt: LocalDateTime?,
    val viewCount: Long,
    val authorName: String,
    val attachments: List<NoticeAttachmentDto>
)

// 매핑 보조
fun Notice.toDetailDto(viewCount: Long, attachments: List<NoticeAttachment>) =
    NoticeDetailDto(
        id = this.id,
        title = this.title,
        content = this.content,
        createdAt = this.createdAt,
        viewCount = viewCount,
        authorName = this.authorName,
        attachments = attachments.sortedBy { it.seq }.map {
            NoticeAttachmentDto(
                id = it.id, seq = it.seq,
                originalFilename = it.originalFilename,
                url = it.url, size = it.size, contentType = it.contentType
            )
        }
    )