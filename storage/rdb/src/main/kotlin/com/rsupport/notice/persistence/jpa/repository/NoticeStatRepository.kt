package com.rsupport.notice.persistence.jpa.repository

import com.rsupport.notice.domain.NoticeStat
import org.springframework.data.jpa.repository.JpaRepository

interface NoticeStatRepository : JpaRepository<NoticeStat, Long> {
    fun findByNoticeId(noticeId: Long): NoticeStat?
}