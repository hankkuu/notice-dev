package com.rsupport.notice.api.adapter

import com.ninjasquad.springmockk.MockkBean
import com.rsupport.notice.api.config.logging.HttpResponseBodyAdvisor
import com.rsupport.notice.api.controller.NoticeController
import com.rsupport.notice.api.controller.model.NoticeDetailDto
import com.rsupport.notice.api.service.port.NoticeCommandPort
import com.rsupport.notice.api.service.port.NoticeQueryPort
import com.rsupport.notice.domain.search.NoticeListDto
import com.rsupport.notice.enums.NoticeSearchTarget
import com.rsupport.notice.response.PageResponse
import io.mockk.every
import io.mockk.just
import io.mockk.runs
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.context.annotation.ComponentScan
import org.springframework.context.annotation.FilterType
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.http.MediaType
import org.springframework.mock.web.MockMultipartFile
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.header
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.time.LocalDate
import java.time.LocalDateTime

@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(
    controllers = [NoticeController::class],
    excludeFilters = [
        ComponentScan.Filter(
            type = FilterType.ASSIGNABLE_TYPE,
            classes = [HttpResponseBodyAdvisor::class]
        )
    ]
)
internal class NoticeControllerTest @Autowired constructor(
    private val mockMvc: MockMvc
) {
    @MockkBean
    lateinit var query: NoticeQueryPort

    @MockkBean
    lateinit var command: NoticeCommandPort

    @Test
    fun create_success_with_files() {
        val payloadJson = """{"title":"t","content":"c","startAt":"2024-01-01T00:00:00","endAt":null,"createdBy":"writer"}"""
        val payload = MockMultipartFile("payload", "payload.json", "application/json", payloadJson.toByteArray())
        val file = MockMultipartFile("files", "a.txt", "text/plain", "hello".toByteArray())

        every { command.create(any(), any()) } returns 1L

        mockMvc.perform(
            multipart("/api/notices")
                .file(payload)
                .file(file)
                .contentType(MediaType.MULTIPART_FORM_DATA)
        )
            .andExpect(status().isCreated)
            .andExpect(header().string("Location", "/api/notices/1"))
            .andExpect(jsonPath("$.data.id").value(1))
    }

    @Test
    fun create_validation_fail_when_title_blank() {
        val payloadJson = """{"title":"","content":"c","startAt":"2024-01-01T00:00:00","endAt":null}"""
        val payload = MockMultipartFile("payload", "payload.json", "application/json", payloadJson.toByteArray())

        mockMvc.perform(
            multipart("/api/notices")
                .file(payload)
                .contentType(MediaType.MULTIPART_FORM_DATA)
        )
            .andExpect(status().isBadRequest)
    }

    @Test
    fun update_success() {
        every { command.update(any(), any(), any()) } returns 10L

        val payloadJson = """{"title":"t2","content":"c2","startAt":"2024-01-02T00:00:00","endAt":null,"updatedBy":"writer2"}"""
        val payload = MockMultipartFile("payload", "payload.json", "application/json", payloadJson.toByteArray())

        mockMvc.perform(
            multipart("/api/notices/{id}", 10)
                .file(payload)
                .with { it.method = "PUT"; it }
                .contentType(MediaType.MULTIPART_FORM_DATA)
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.id").value(10))
    }

    @Test
    fun delete_success_returns_204() {
        every { command.delete(any()) } just runs

        mockMvc.perform(delete("/api/notices/{id}", 7))
            .andExpect(status().isNoContent)
    }

    @Test
    fun detail_success() {
        val dto = NoticeDetailDto(
            id = 5, title = "t", content = "c",
            createdAt = LocalDateTime.now(), attachments = emptyList(),
            viewCount = 10, authorName = "writer"
        )
        every { query.getDetail(5) } returns dto

        mockMvc.perform(get("/api/notices/{id}", 5))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.id").value(5))
            .andExpect(jsonPath("$.data.title").value("t"))
    }

    @Test
    fun list_success_with_params() {
        val page = PageImpl(
            listOf(NoticeListDto(1, "t", false, LocalDateTime.now(), 5L, "writer")),
            PageRequest.of(0, 20),
            1
        )

        every { query.search(any(), any()) } returns PageResponse.of(page)

        mockMvc.perform(
            get("/api/notices")
                .param("query", "hello")
                .param("target", NoticeSearchTarget.TITLE_CONTENT.name)
                .param("from", LocalDate.now().minusDays(1).toString())
                .param("to", LocalDate.now().toString())
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.data[0].title").value("t"))
    }
}
