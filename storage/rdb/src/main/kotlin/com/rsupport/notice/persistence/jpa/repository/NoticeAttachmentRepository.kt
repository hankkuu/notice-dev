package com.rsupport.notice.persistence.jpa.repository

import com.rsupport.notice.domain.NoticeAttachment
import org.springframework.data.jpa.repository.JpaRepository

interface NoticeAttachmentRepository: JpaRepository<NoticeAttachment, Long> {
}