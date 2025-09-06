package com.rsupport.notice.api.domain

import com.rsupport.notice.domain.Notice
import com.rsupport.notice.domain.NoticeAttachment
import com.rsupport.notice.response.exception.BusinessException
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.time.LocalDateTime

internal class NoticeDomainTest {

    @Test
    fun validatePeriod_throws_when_end_before_start() {
        val start = LocalDateTime.of(2024,1,2,0,0)
        val end   = LocalDateTime.of(2024,1,1,0,0)
        val n = Notice("t","c", start, end, "writer", )
        val ex = assertThrows(BusinessException::class.java) { n.validatePeriod() }
        assertTrue(ex.message?.contains("종료") == true)
    }

    @Test
    fun add_remove_attachment_sets_bidirectional() {
        val n = Notice("t","c", LocalDateTime.now(), null, "writer", )
        val a = NoticeAttachment(1, "f", "k", "text/plain", 1, "u")

        n.addAttachment(a)
        assertTrue(n.attachments.contains(a))
        assertEquals(n, a.notice)

        n.removeAttachment(a)
        assertFalse(n.attachments.contains(a))
        assertNull(a.notice)
    }
}
