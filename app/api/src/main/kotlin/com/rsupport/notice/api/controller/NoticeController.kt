package com.rsupport.notice.api.controller

import com.rsupport.notice.api.controller.model.NoticeCreateRequest
import com.rsupport.notice.api.controller.model.NoticeDetailDto
import com.rsupport.notice.api.controller.model.NoticeUpdateRequest
import com.rsupport.notice.api.service.port.NoticeCommandPort
import com.rsupport.notice.api.service.port.NoticeQueryPort
import com.rsupport.notice.domain.search.NoticeListDto
import com.rsupport.notice.domain.search.NoticeSearch
import com.rsupport.notice.enums.NoticeSearchTarget
import com.rsupport.notice.response.ApiResponse
import com.rsupport.notice.response.PageResponse
import com.rsupport.notice.response.toUri
import io.swagger.v3.oas.annotations.Operation
import jakarta.validation.Valid
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RequestPart
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import java.time.LocalDate

@Validated
@RestController
@RequestMapping("/api/notices")
class NoticeController(
    private val query: NoticeQueryPort,
    private val command: NoticeCommandPort,
) {

    /**
     * - payload: NoticeCreateRequest (application/json)
     * - files:   MultipartFile[] (optional)
     */
    @Operation(summary = "공지 등록 (멀티파트: JSON + 파일들)")
    @PostMapping(consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun create(
        @RequestPart("payload") @Valid payload: NoticeCreateRequest,
        @RequestPart("files", required = false) files: List<MultipartFile>?
    ): ResponseEntity<ApiResponse<Map<String, Long>>> {
        // TODO: SecurityContext에서 실제 사용자 (회원 기능)
        val id = command.create(
            req = payload,
            files = files.orEmpty()
        )
        return ResponseEntity.created("/api/notices/$id".toUri())
            .body(ApiResponse.success(mapOf("id" to id)))
    }

    @Operation(summary = "공지 수정 (전체 교체 전략, 멀티파트)")
    @PutMapping("/{id}", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun update(
        @PathVariable id: Long,
        @RequestPart("payload") @Valid payload: NoticeUpdateRequest,
        @RequestPart("files", required = false) files: List<MultipartFile>?
    ): ResponseEntity<ApiResponse<Map<String, Long>>> {
        val updatedId = command.update(id, payload, files.orEmpty())
        return ResponseEntity.ok(ApiResponse.success(mapOf("id" to updatedId)))
    }

    @Operation(summary = "공지 삭제")
    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long): ResponseEntity<Unit> {
        command.delete(id)
        return ResponseEntity.noContent().build()
    }

    @Operation(summary = "공지 상세 조회 (조회수 증가 비동기)")
    @GetMapping("/{id}")
    fun detail(@PathVariable id: Long): ResponseEntity<ApiResponse<NoticeDetailDto>> =
        ResponseEntity.ok(
            ApiResponse.success(query.getDetail(id))
        )

    /**
     * - query: 검색어
     * - target: TITLE or TITLE_CONTENT
     * - from, to: 등록일자(YYYY-MM-DD)
     */
    @Operation(summary = "공지 목록/검색")
    @GetMapping
    fun list(
        @RequestParam(required = false) query: String?,
        @RequestParam(required = false, defaultValue = "TITLE_CONTENT") target: NoticeSearchTarget,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) from: LocalDate?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) to: LocalDate?,
        @PageableDefault(size = 20) pageable: Pageable
    ): ResponseEntity<ApiResponse<PageResponse<NoticeListDto>>> {
        val condition = NoticeSearch(query = query, target = target, fromDate = from, toDate = to)
        return ResponseEntity.ok()
            .body(ApiResponse.success(this.query.search(condition, pageable)))
    }

}