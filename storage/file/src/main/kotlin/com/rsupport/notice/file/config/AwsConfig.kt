package com.rsupport.notice.file.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Configuration
import org.springframework.validation.annotation.Validated

@Validated
@Configuration
@EnableConfigurationProperties(value = [AwsConfig.Properties::class])
class AwsConfig {
    @ConfigurationProperties(prefix = "aws")
    data class Properties(
        val region: String = "",
        val s3: S3 = S3()
    ) {
        data class S3(
            val bucket: String = ""
        )
    }
}