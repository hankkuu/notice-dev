package com.rsupport.notice.domain.search

import com.rsupport.notice.enums.NoticeSearchTarget
import java.time.LocalDate

data class NoticeSearch(
    val query: String? = null,
    val target: NoticeSearchTarget = NoticeSearchTarget.TITLE_CONTENT,
    val fromDate: LocalDate? = null,   // 등록일자 시작(포함)
    val toDate: LocalDate? = null      // 등록일자 끝(포함)
)
