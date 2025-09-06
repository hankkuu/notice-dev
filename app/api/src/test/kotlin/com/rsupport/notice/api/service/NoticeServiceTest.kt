package com.rsupport.notice.api.service

import com.rsupport.notice.api.controller.model.NoticeCreateRequest
import com.rsupport.notice.api.controller.model.NoticeUpdateRequest
import com.rsupport.notice.domain.Notice
import com.rsupport.notice.domain.NoticeAttachment
import com.rsupport.notice.domain.NoticeStat
import com.rsupport.notice.domain.search.NoticeListDto
import com.rsupport.notice.domain.search.NoticeSearch
import com.rsupport.notice.file.model.S3File
import com.rsupport.notice.file.port.FilePort
import com.rsupport.notice.persistence.jpa.repository.NoticeRepository
import com.rsupport.notice.persistence.jpa.repository.NoticeStatRepository
import io.mockk.*
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.context.ApplicationEventPublisher
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.web.multipart.MultipartFile
import java.time.LocalDateTime
import java.util.*

internal class NoticeServiceTest {

    private lateinit var repository: NoticeRepository
    private lateinit var noticeStatRepository: NoticeStatRepository
    private lateinit var filePort: FilePort
    private lateinit var service: NoticeService
    private lateinit var eventPublisher: ApplicationEventPublisher

    // 테스트 전용 리플렉션 헬퍼
    private fun Notice.setIdForTest(value: Long) {
        var c: Class<*>? = this.javaClass
        while (c != null) {
            try {
                val f = c.getDeclaredField("id")
                f.isAccessible = true
                f.set(this, value)
                return
            } catch (e: NoSuchFieldException) {
                c = c.superclass
            }
        }
        throw NoSuchFieldException("Field 'id' not found in class hierarchy of ${this.javaClass.name}")
    }


    @BeforeEach
    fun setUp() {
        repository = mockk(relaxed = true)
        noticeStatRepository = mockk(relaxed = true)
        filePort = mockk()
        eventPublisher = mockk(relaxed = true)
        service = NoticeService(repository, noticeStatRepository, filePort, eventPublisher)
    }

    @AfterEach
    fun tearDown() {
        clearAllMocks()
    }

    @Test
    fun create_maps_s3files_to_attachments_with_seq() {
        val now = LocalDateTime.now()
        val req = NoticeCreateRequest("t", "c", now, null, "test")
        val files: List<MultipartFile> = emptyList()

        every { filePort.upload(any()) } returns listOf(
            S3File("k1","n1",1,"text/plain","1".toByteArray(), "u1"),
            S3File("k2","n2",2,"text/plain","2".toByteArray(), "u2")
        )
        val noticeSlot = slot<Notice>()
        every { repository.save(capture(noticeSlot)) } answers {
            val n = noticeSlot.captured
            n.setIdForTest(100L)
            n
        }

        every { noticeStatRepository.save(any<NoticeStat>()) } answers { firstArg() }

        val id = service.create(req, files)

        assertThat(id).isEqualTo(100L)
        assertThat(noticeSlot.captured.attachments).hasSize(2)
        assertThat(noticeSlot.captured.attachments.map { it.seq }).containsExactly(1, 2)
        assertThat(noticeSlot.captured.attachments.map { it.originalFilename }).containsExactly("n1", "n2")
    }

    @Test
    fun update_replaces_all_attachments() {
        val now = LocalDateTime.now()
        val notice = Notice("t", "c", now, null, "test", ).apply {
            addAttachment(NoticeAttachment(1, "old1", "key1", "text/plain", 10, "url1"))
            addAttachment(NoticeAttachment(2, "old2", "key2", "text/plain", 20, "url2"))
            setIdForTest(1L)
        }
        every { repository.findById(1L) } returns Optional.of(notice)
        every { filePort.upload(any()) } returns listOf(
            S3File("k3","n3",3,"text/plain","3".toByteArray(), "u3")
        )
        every { repository.save(any()) } returns notice

        val req = NoticeUpdateRequest("t2", "c2", now.plusDays(1), null, "test")
        val result = service.update(1L, req, emptyList())

        assertThat(result).isEqualTo(1L)
        assertThat(notice.title).isEqualTo("t2")
        assertThat(notice.attachments).hasSize(1)
        assertThat(notice.attachments.first().originalFilename).isEqualTo("n3")
    }

    @Test
    fun delete_calls_repository() {
        every { repository.deleteById(9L) } just runs

        service.delete(9L)

        verify(exactly = 1) { repository.deleteById(9L) }
    }

    @Test
    fun search_delegates_to_repository() {
        val cond = NoticeSearch(query = "q")
        val page = PageImpl(listOf(NoticeListDto(1,"t", false, LocalDateTime.now(), 5L ,"writer")))
        every { repository.searchList(cond, any()) } returns page

        val result = service.search(cond, PageRequest.of(0, 10))

        assertThat(result.data).hasSize(1)
        verify(exactly = 1) { repository.searchList(cond, any()) }
    }
}
