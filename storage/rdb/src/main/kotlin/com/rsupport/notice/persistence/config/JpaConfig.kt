package com.rsupport.notice.persistence.config

import com.rsupport.notice.Constant.JPA_ENTITY_PACKAGE_NAME
import com.rsupport.notice.Constant.JPA_REPOSITORY_PACKAGE_NAME
import org.springframework.boot.autoconfigure.domain.EntityScan
import org.springframework.context.annotation.Configuration
import org.springframework.data.jpa.repository.config.EnableJpaAuditing
import org.springframework.data.jpa.repository.config.EnableJpaRepositories

@Configuration
@EnableJpaAuditing
@EntityScan(basePackages = [JPA_ENTITY_PACKAGE_NAME])
@EnableJpaRepositories(basePackages = [JPA_REPOSITORY_PACKAGE_NAME], repositoryImplementationPostfix = "Impl")
class JpaConfig