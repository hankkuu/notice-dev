package com.rsupport.notice.api.suppot

import com.rsupport.notice.domain.Notice
import com.rsupport.notice.domain.NoticeAttachment
import jakarta.persistence.EntityManager
import java.time.LocalDateTime
import kotlin.random.Random

object Fixtures {

    fun notice(
        title: String = "공지 ${Random.nextInt(1000)}",
        content: String = "내용입니다.",
        startAt: LocalDateTime = LocalDateTime.now().minusDays(1),
        endAt: LocalDateTime? = null,
        attachments: Int = 0
    ): Notice {
        val n = Notice(
            title = title,
            content = content,
            startAt = startAt,
            endAt = endAt,
            authorName = "test"
        )

        repeat(attachments) { idx ->
            n.addAttachment(attachment(seq = idx + 1, name = "file-$idx.png"))
        }
        return n
    }

    fun attachment(
        seq: Int = 1,
        name: String = "file.png",
        size: Long = 1280L,
        contentType: String = "image/png"
    ) = NoticeAttachment(
        seq = seq,
        originalFilename = name,
        storedKey = "s3://bucket/${name}",
        contentType = contentType,
        size = size,
        url = null
    )


    /**
     * 간단 대량 데이터 삽입(테스트용)
     */
    fun persistNotices(
        em: EntityManager,
        count: Int = 20,
        withAttachmentEvery: Int = 3,
        withViewEvery: Int = 2
    ): List<Notice> {
        val list = (1..count).map { i ->
            val n = notice(
                title = "공지-$i",
                content = if (i % 2 == 0) "쿠폰 내용" else "포인트 내용",
                attachments = if (i % withAttachmentEvery == 0) 2 else 0
            )
            em.persist(n)

            n
        }
        em.flush()
        em.clear()
        return list
    }
}