package com.rsupport.notice.response

import com.fasterxml.jackson.annotation.JsonInclude
import org.springframework.data.domain.Page
import java.net.URI

@JsonInclude(JsonInclude.Include.NON_NULL)
data class ApiResponse<T>(
    val code: String? = null,
    val message: String? = null,
    val data: T? = null
) {
    companion object {
        fun error(code: String, message: String?): ApiResponse<Unit> {
            return ApiResponse(code= code, message = message)
        }

        fun <T> success(data: T?): ApiResponse<T> = ApiResponse(data = data)
    }
}

@JsonInclude(JsonInclude.Include.NON_NULL)
data class PageResponse<T>(
    val data: List<T> = listOf(),
    val totalPage: Int? = null,
    val totalCount: Long? = null,
    val pageSize: Int? = null,
    val isFirst: Boolean? = null,
    val isLast: Boolean? = null,
    val hasNext: Boolean? = null,
    val hasPrevious: Boolean? = null,
) {
    companion object {
        fun <T> of(page: Page<T>): PageResponse<T> {
            return PageResponse(
                data = page.content,
                totalPage = page.totalPages,
                totalCount = page.totalElements,
                pageSize = page.size,
                isFirst = page.isFirst,
                isLast = page.isLast,
                hasNext = page.hasNext(),
                hasPrevious = page.hasPrevious()
            )
        }
    }
}

@JsonInclude(JsonInclude.Include.NON_NULL)
data class CursorPagingResponse<T>(
    val data: List<T> = listOf(),
    val offset: Long? = null,
    val totalCount: Long? = null,
    val hasNext: Boolean? = null,
    val contentSize: Int? = null
)

fun String.toUri(): URI = URI.create(this)