package com.rsupport.notice

object Constant {
    // HTTP HEADER
    const val X_API_KEY: String = "x-api-key"

    // DATE FORMAT
    const val APPLICATION_TIMEZONE = "Asia/Seoul"
    const val APPLICATION_DATE_FORMAT: String = "yyyy-MM-dd"
    const val APPLICATION_DATETIME_FORMAT: String = "yyyy-MM-dd'T'HH:mm:ss"

    // PACKAGE NAME
    const val APPLICATION_BASE_PACKAGE = "com.rsupport.notice"

    // PERSISTENCE PACKAGE NAME
    const val JPA_REPOSITORY_PACKAGE_NAME = "com.rsupport.notice.persistence.jpa.repository"
    const val R2DBC_REPOSITORY_PACKAGE_NAME = "com.rsupport.notice.persistence.r2dbc.repository"

    // DOMAIN
    const val JPA_ENTITY_PACKAGE_NAME = "com.rsupport.notice.domain"
    const val R2DBC_ENTITY_PACKAGE_NAME = "com.rsupport.notice.persistence.r2dbc.model"
}