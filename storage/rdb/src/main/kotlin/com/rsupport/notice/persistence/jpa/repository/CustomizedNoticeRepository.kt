package com.rsupport.notice.persistence.jpa.repository

import com.rsupport.notice.domain.search.NoticeListDto
import com.rsupport.notice.domain.search.NoticeSearch
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface CustomizedNoticeRepository {
    fun searchList(condition: NoticeSearch, pageable: Pageable): Page<NoticeListDto>
}