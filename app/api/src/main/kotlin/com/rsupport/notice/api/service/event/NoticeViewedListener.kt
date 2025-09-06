package com.rsupport.notice.api.service.event

import com.rsupport.notice.api.service.event.model.NoticeViewedEvent
import com.rsupport.notice.persistence.jpa.repository.NoticeStatRepository
import org.springframework.context.event.EventListener
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Component
class NoticeViewedListener(
    private val statRepo: NoticeStatRepository
) {

    @Async
    @Transactional
    @EventListener
    fun on(event: NoticeViewedEvent) {
        val stat = statRepo.findByNoticeId(event.noticeId)
            ?: return // 생성 시점에 만드는 설계라면 null 아닐 것
        stat.increaseView(LocalDateTime.now())
        // 트랜잭션 커밋 시점에 flush
    }
}