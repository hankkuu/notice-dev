package com.rsupport.notice.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.MapsId
import jakarta.persistence.OneToOne
import jakarta.persistence.Table
import java.time.LocalDateTime

@Entity
@Table(name = "notice_stat")
class NoticeStat(

    @MapsId
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "notice_id")
    var notice: Notice,

    @Column(nullable = false)
    var viewCount: Long = 0L,

    @Column(nullable = true)
    var lastViewedAt: LocalDateTime? = null
) {

    @Id
    var noticeId: Long? = null

    fun increaseView(now: LocalDateTime = LocalDateTime.now()) {
        viewCount += 1
        lastViewedAt = now
    }
}