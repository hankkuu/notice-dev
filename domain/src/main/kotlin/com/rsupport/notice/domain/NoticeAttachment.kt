package com.rsupport.notice.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Index
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table

@Entity
@Table(
    name = "notice_attachment",
    indexes = [
        Index(name = "idx_notice_attachment_notice_seq", columnList = "notice_id,seq")
    ]
)
class NoticeAttachment(
    @Column(nullable = false)
    var seq: Int, // 노출 순서

    @Column(nullable = false, length = 255)
    var originalFilename: String,

    @Column(nullable = false, length = 512)
    var storedKey: String,   // S3 Key / 경로 / 파일 식별자

    @Column(nullable = true, length = 255)
    var contentType: String? = null,

    @Column(nullable = false)
    var size: Long = 0L,

    @Column(nullable = true, length = 1024)
    var url: String? = null  // 사전 서명 URL을 생성해서 내려줄 수도 있음
) : AuditableEntity() {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "notice_id")
    var notice: Notice? = null
}