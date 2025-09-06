package com.rsupport.notice.file

import com.rsupport.notice.file.config.AwsConfig
import com.rsupport.notice.file.model.S3File
import com.rsupport.notice.file.port.FilePort
import com.rsupport.notice.response.exception.BusinessException
import com.rsupport.notice.response.exception.ErrorCode
import com.rsupport.notice.util.log.logger
import org.springframework.core.env.Environment
import org.springframework.stereotype.Component
import org.springframework.web.multipart.MultipartFile
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider
import software.amazon.awssdk.core.sync.RequestBody
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.model.GetUrlRequest
import software.amazon.awssdk.services.s3.model.ObjectCannedACL
import software.amazon.awssdk.services.s3.model.PutObjectRequest
import software.amazon.awssdk.services.s3.model.S3Exception
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*

@Component
class FileAdapter(
    private val environment: Environment,
    private val aws: AwsConfig.Properties
) : FilePort {

    companion object {
        private const val CATEGORY: String = "NOTICE"
        private const val MAX_FILENAME_LENGTH = 100
        private const val MAX_KEY_LENGTH = 255
        private val DATE_FMT: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        private val TIME_FMT: DateTimeFormatter = DateTimeFormatter.ofPattern("HH-mm-ss")
    }

    private fun activeProfile(): String =
        environment.activeProfiles.firstOrNull().orEmpty().ifBlank { "default" }


    private fun buildS3Key(profile: String, now: LocalDateTime): String {
        val uid = UUID.randomUUID().toString()
        val datePart = now.format(DATE_FMT)
        val timePart = now.format(TIME_FMT)
        return "$profile/$CATEGORY/$datePart/$timePart-$uid"
    }

    private fun toS3Files(files: List<MultipartFile>): List<S3File> {
        val profile = activeProfile()
        val now = LocalDateTime.now()

        return files.map { file ->
            val fileName = (file.originalFilename ?: "default").trim()
            if (fileName.length > MAX_FILENAME_LENGTH) {
                throw BusinessException(
                    ErrorCode.ERROR,
                    "파일명은 $MAX_FILENAME_LENGTH 자 이내로 등록 가능합니다."
                )
            }

            val key = buildS3Key(profile, now)
            if (key.length > MAX_KEY_LENGTH) {
                throw BusinessException(
                    ErrorCode.ERROR,
                    "파일 경로는 $MAX_KEY_LENGTH 자 이내로 등록 가능합니다."
                )
            }

            val contentType = file.contentType ?: "application/octet-stream"
            S3File(
                s3Key = key,
                fileName = fileName,
                fileSize = file.size,
                contentType = contentType,
                fileByte = file.bytes
            )
        }
    }

    private fun s3Client(): S3Client =
        S3Client.builder()
            .region(Region.of(aws.region))
            .credentialsProvider(DefaultCredentialsProvider.create())
            .build()



    override fun upload(files: List<MultipartFile>): List<S3File> {
        if (files.isEmpty()) return emptyList()

        val s3Files = toS3Files(files)

        try {
            s3Client().use { client ->
                val updated = mutableListOf<S3File>()

                for (file in s3Files) {
                    val putReq = PutObjectRequest.builder()
                        .bucket(aws.s3.bucket)
                        .key(file.s3Key)
                        .contentType(file.contentType)
                        .contentLength(file.fileSize)
                        .acl(ObjectCannedACL.PUBLIC_READ) // 공개 읽기만 허용
                        .build()

                    client.putObject(putReq, RequestBody.fromBytes(file.fileByte))

                    val urlReq = GetUrlRequest.builder()
                        .bucket(aws.s3.bucket)
                        .key(file.s3Key)
                        .build()

                    val url = client.utilities().getUrl(urlReq).toExternalForm()
                    updated.add(file.withS3Url(url))
                }

                return updated
            }
        } catch (e: S3Exception) {
            logger().error("S3 업로드 중 오류 발생: ${e.awsErrorDetails()?.errorMessage() ?: e.message}", e)
            throw BusinessException(ErrorCode.ERROR, "파일 업로드에 실패했습니다. 잠시 후 다시 시도해주세요.", e)
        } catch (e: Exception) {
            logger().error("파일 업로드 처리 중 알 수 없는 오류 발생: ${e.message}", e)
            throw BusinessException(ErrorCode.ERROR, "파일 업로드에 실패했습니다. 잠시 후 다시 시도해주세요.", e)
        }
    }

}