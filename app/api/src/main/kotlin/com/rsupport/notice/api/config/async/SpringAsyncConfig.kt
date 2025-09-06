package com.rsupport.notice.api.config.async

import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.scheduling.annotation.AsyncConfigurer
import org.springframework.scheduling.annotation.EnableAsync
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor
import java.util.concurrent.Executor


@Configuration
@EnableAsync
class SpringAsyncConfig : AsyncConfigurer {
    //별도 설정을 하지 않은 경우, CorePoolSize 는 1, MaxPoolSize, QueueCapacity 는 Integer.MAX_VALUE 로 정의되어 있고, warning 레벨의 log
    override fun getAsyncExecutor(): Executor {
        val threadPoolTaskExecutor = ThreadPoolTaskExecutor()
        threadPoolTaskExecutor.corePoolSize = 10 // thread-pool 에 항상 살아있는 thread 최소 개수
        //threadPoolTaskExecutor.maxPoolSize = 10 // thread-pool 에서 사용 가능한 최대 thread 개수
        //threadPoolTaskExecutor.queueCapacity = 10000 // thread-pool 에서 사용할 최대 queue 크기
        threadPoolTaskExecutor.setThreadNamePrefix("ASYNC-WORKER")
        threadPoolTaskExecutor.setWaitForTasksToCompleteOnShutdown(true)
        threadPoolTaskExecutor.setAwaitTerminationSeconds(60)
        threadPoolTaskExecutor.initialize()
        return threadPoolTaskExecutor
    }

    override fun getAsyncUncaughtExceptionHandler(): AsyncUncaughtExceptionHandler {
        return CustomAsyncUncaughtExceptionHandler()
    }

    @Bean
    fun customAsyncUncaughtExceptionHandler(): AsyncUncaughtExceptionHandler {
        return CustomAsyncUncaughtExceptionHandler()
    }
}

