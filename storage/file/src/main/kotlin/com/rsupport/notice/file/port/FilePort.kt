package com.rsupport.notice.file.port

import com.rsupport.notice.file.model.S3File
import org.springframework.web.multipart.MultipartFile

interface FilePort {
    fun upload(files: List<MultipartFile>): List<S3File>
}