package com.rsupport.notice.persistence.jpa.repository

import com.rsupport.notice.domain.Notice
import org.springframework.data.jpa.repository.JpaRepository

interface NoticeRepository : JpaRepository<Notice, Long>, CustomizedNoticeRepository {
}