package com.rsupport.notice.api.repository

import com.querydsl.jpa.impl.JPAQueryFactory
import com.rsupport.notice.domain.Notice
import com.rsupport.notice.domain.NoticeAttachment
import com.rsupport.notice.domain.search.NoticeSearch
import com.rsupport.notice.enums.NoticeSearchTarget
import com.rsupport.notice.persistence.jpa.repository.custom.CustomizedNoticeRepositoryImpl
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import jakarta.persistence.EntityManager
import org.springframework.boot.autoconfigure.domain.EntityScan
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.data.domain.AuditorAware
import org.springframework.data.domain.PageRequest
import org.springframework.data.jpa.repository.config.EnableJpaAuditing
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

@DataJpaTest
@EntityScan("com.rsupport.notice.domain")
@Import(CustomizedNoticeRepositoryImplTest.AuditingTestConfig::class)
internal class CustomizedNoticeRepositoryImplTest @Autowired constructor(
    private val em: EntityManager
) {
    private lateinit var repository: CustomizedNoticeRepositoryImpl

    private fun persistNotice(title: String, content: String, createdAt: LocalDateTime): Notice {
        val n = Notice(title, content, createdAt, null, "test", )
        em.persist(n)
        return n
    }

    private fun addAttachment(notice: Notice) {
        val att = NoticeAttachment(1, "f", "k", "text/plain", 1, "u")
        notice.addAttachment(att)
        em.persist(att)
    }

    @TestConfiguration
    @EnableJpaAuditing
    class AuditingTestConfig {
        @Bean
        fun auditorAware(): AuditorAware<String> = AuditorAware { Optional.of("test") }
    }

    @BeforeEach
    fun setUp() {
        repository = CustomizedNoticeRepositoryImpl(JPAQueryFactory(em))
    }

    @Test
    fun search_filters_by_title_or_content_and_date_range() {
        val d1 = persistNotice("hello title", "xxx", LocalDateTime.of(2024,1,1,10,0))
        val d2 = persistNotice("other", "hello content", LocalDateTime.of(2024,1,2,10,0))
        val d3 = persistNotice("nope", "nope", LocalDateTime.of(2024,1,3,10,0))
        addAttachment(d1); addAttachment(d2)
        em.flush(); em.clear()

        val today = LocalDate.now()
        val cond = NoticeSearch(
            query = "hello",
            target = NoticeSearchTarget.TITLE_CONTENT,
            fromDate = today.minusDays(1),
            toDate   = today.plusDays(1)
        )
        val page = repository.searchList(cond, PageRequest.of(0, 10))

        assertThat(page.content).hasSize(2)
        assertThat(page.content.map { it.hasAttachment }.toSet()).containsExactly(true)
    }



}
