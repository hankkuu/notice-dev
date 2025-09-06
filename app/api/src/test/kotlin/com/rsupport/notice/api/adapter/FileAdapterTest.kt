package com.rsupport.notice.api.adapter


import com.rsupport.notice.file.FileAdapter
import com.rsupport.notice.file.config.AwsConfig
import com.rsupport.notice.response.exception.BusinessException
import io.mockk.clearAllMocks
import io.mockk.mockk
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.core.env.Environment
import org.springframework.mock.web.MockMultipartFile
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider
import software.amazon.awssdk.core.sync.RequestBody
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.S3Utilities
import software.amazon.awssdk.services.s3.model.GetUrlRequest
import software.amazon.awssdk.services.s3.model.PutObjectRequest
import java.net.URL
import kotlin.test.assertEquals
import kotlin.test.assertTrue

internal class FileAdapterTest {

    private lateinit var env: Environment
    private lateinit var props: AwsConfig.Properties

    @BeforeEach
    fun setup() {
        env = mockk()
        every { env.activeProfiles } returns arrayOf("test")

        val s3Props = AwsConfig.Properties.S3(bucket = "bucket")
        props = AwsConfig.Properties(region = "ap-northeast-2", s3 = s3Props)

        // Static mocking
        mockkStatic(S3Client::class)
        mockkStatic(DefaultCredentialsProvider::class)

        // S3Client.builder() mock
        val builder = mockk<software.amazon.awssdk.services.s3.S3ClientBuilder>()
        val client = mockk<S3Client>(relaxed = true)
        val utils = mockk<S3Utilities>()

        every { S3Client.builder() } returns builder
        every { builder.region(any<Region>()) } returns builder
        every { builder.credentialsProvider(any()) } returns builder
        every { builder.build() } returns client

        every { client.utilities() } returns utils
        every { utils.getUrl(any<GetUrlRequest>()) } returns URL("https://bucket.s3.amazonaws.com/test/key")

        // putObject 동작 스텁
        every { client.putObject(any<PutObjectRequest>(), any<RequestBody>()) } returns null

        // DefaultCredentialsProvider.create()
        val dcp = mockk<DefaultCredentialsProvider>()
        every { DefaultCredentialsProvider.create() } returns dcp
    }

    @AfterEach
    fun tearDown() {
        unmockkStatic(S3Client::class)
        unmockkStatic(DefaultCredentialsProvider::class)
        clearAllMocks()
    }

    @Test
    fun upload_success_returns_url() {
        val adapter = FileAdapter(env, props)

        val file = MockMultipartFile("files", "hello.txt", "text/plain", "hi".toByteArray())
        val result = adapter.upload(listOf(file))

        assertEquals(1, result.size)
        assertTrue(result.first().s3Url!!.startsWith("https://"))
        assertEquals("hello.txt", result.first().fileName)
    }

    @Test
    fun upload_rejects_filename_too_long() {
        val adapter = FileAdapter(env, props)
        val longName = "a".repeat(101) + ".txt"
        val file = MockMultipartFile("files", longName, "text/plain", "hi".toByteArray())

        try {
            adapter.upload(listOf(file))
        } catch (e: BusinessException) {
            assertTrue(e.message?.contains("업로드") == true || e.message?.contains("등록") == true)
            return
        }
        error("예외가 발생해야 합니다")
    }
}
