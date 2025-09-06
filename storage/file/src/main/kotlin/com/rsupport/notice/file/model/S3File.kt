package com.rsupport.notice.file.model

data class S3File(
    val s3Key: String,
    val fileName: String,
    val fileSize: Long,
    val contentType: String,
    val fileByte: ByteArray,
    val s3Url: String? = null
) {
    fun withS3Url(url: String): S3File = copy(s3Url = url)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is S3File) return false
        return s3Key == other.s3Key &&
                fileName == other.fileName &&
                fileSize == other.fileSize &&
                contentType == other.contentType
    }

    override fun hashCode(): Int {
        var result = s3Key.hashCode()
        result = 31 * result + fileName.hashCode()
        result = 31 * result + fileSize.hashCode()
        result = 31 * result + contentType.hashCode()
        return result
    }

}

