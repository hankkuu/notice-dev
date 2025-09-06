package com.rsupport.notice.domain

import com.rsupport.notice.response.exception.BusinessException
import com.rsupport.notice.response.exception.ErrorCode
import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Index
import jakarta.persistence.OneToMany
import jakarta.persistence.PrePersist
import jakarta.persistence.PreUpdate
import jakarta.persistence.Table
import org.hibernate.annotations.BatchSize
import org.hibernate.annotations.SQLDelete
import org.hibernate.annotations.SQLRestriction
import java.time.LocalDateTime

@Entity
@Table(
    name = "notice",
    indexes = [
        Index(name = "idx_notice_title", columnList = "title")
    ]
)
@SQLDelete(sql = "UPDATE notice SET deleted = true WHERE id = ?")
@SQLRestriction("deleted = false")
class Notice(
    @Column(name = "title", nullable = false, length = 200)
    var title: String,

    @Column(name = "content", nullable = false, length = 4000)
    var content: String,

    // 공지 노출 기간
    @Column(name = "started_at", nullable = false)
    var startAt: LocalDateTime,

    @Column(name = "end_at", nullable = true)
    var endAt: LocalDateTime? = null,

    @Column(name = "author_name", nullable = false, updatable = false, length = 50)
    var authorName: String,

    @BatchSize(size = 100)
    @OneToMany(mappedBy = "notice", cascade = [CascadeType.ALL], orphanRemoval = true, fetch = FetchType.LAZY)
    val attachments: MutableList<NoticeAttachment> = mutableListOf(),

    // 소프트 삭제 플래그
    @Column(nullable = false)
    var deleted: Boolean = false
): AuditableEntity() {

    companion object {
        fun of(title: String, content: String, startAt: LocalDateTime, endAt: LocalDateTime?, authorName: String): Notice {
            return Notice(title, content, startAt, endAt, authorName)
        }
    }

    // 도메인 보조 메서드
    fun addAttachment(att: NoticeAttachment) {
        att.notice = this
        attachments.add(att)
    }

    fun removeAttachment(att: NoticeAttachment) {
        attachments.remove(att)
        att.notice = null
    }

    @PrePersist
    @PreUpdate
    fun validatePeriod() {
        if (endAt != null && endAt!!.isBefore(startAt)) {
            throw BusinessException(ErrorCode.VALIDATION_ERROR, "공지 종료일시는 시작일시보다 빠를 수 없습니다.")
        }
    }

    fun validateWriter(updatedBy: String) {
        if(authorName != updatedBy)
            throw BusinessException(ErrorCode.VALIDATION_ERROR, "공지 작성자만 수정/삭제할 수 있습니다.")
    }

}