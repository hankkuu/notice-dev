package com.rsupport.notice.api.service.port

import com.rsupport.notice.api.controller.model.NoticeCreateRequest
import com.rsupport.notice.api.controller.model.NoticeUpdateRequest
import org.springframework.web.multipart.MultipartFile

interface NoticeCommandPort {
    fun create(req: NoticeCreateRequest, files: List<MultipartFile>): Long

    fun update(id: Long, req: NoticeUpdateRequest, files: List<MultipartFile>): Long

    fun delete(id: Long)
}