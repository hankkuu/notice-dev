package com.rsupport.notice.api.service.port

import com.rsupport.notice.api.controller.model.NoticeDetailDto
import com.rsupport.notice.domain.search.NoticeListDto
import com.rsupport.notice.domain.search.NoticeSearch
import com.rsupport.notice.response.PageResponse
import org.springframework.data.domain.Pageable

interface NoticeQueryPort {
    fun getDetail(id: Long, increaseView: Boolean = true): NoticeDetailDto

    fun search(cond: NoticeSearch, pageable: Pageable): PageResponse<NoticeListDto>
}