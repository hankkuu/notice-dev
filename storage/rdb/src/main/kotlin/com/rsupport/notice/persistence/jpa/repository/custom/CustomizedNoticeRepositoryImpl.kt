package com.rsupport.notice.persistence.jpa.repository.custom

import com.querydsl.core.BooleanBuilder
import com.querydsl.core.types.Order
import com.querydsl.core.types.OrderSpecifier
import com.querydsl.core.types.Projections
import com.querydsl.jpa.JPAExpressions
import com.querydsl.jpa.impl.JPAQueryFactory
import com.rsupport.notice.domain.search.NoticeListDto
import com.rsupport.notice.domain.search.NoticeSearch
import com.rsupport.notice.enums.NoticeSearchTarget
import com.rsupport.notice.persistence.jpa.repository.CustomizedNoticeRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.time.LocalDateTime
import com.rsupport.notice.domain.QNotice.notice as notice
import com.rsupport.notice.domain.QNoticeAttachment.noticeAttachment as attachment
import com.rsupport.notice.domain.QNoticeStat.noticeStat as stat

@Repository
class CustomizedNoticeRepositoryImpl(
    private val query: JPAQueryFactory
): CustomizedNoticeRepository {

    private fun LocalDate?.toStart(): LocalDateTime? = this?.atStartOfDay()
    private fun LocalDate?.toEndExclusive(): LocalDateTime? = this?.plusDays(1)?.atStartOfDay() // 포함 검색을 위해 [from, to+1) 구간 사용


    private fun buildWhere(condition: NoticeSearch): BooleanBuilder {
        val where = BooleanBuilder().and(notice.deleted.isFalse)

        condition.fromDate?.toStart()?.let { where.and(notice.createdAt.goe(it)) }
        condition.toDate?.toEndExclusive()?.let { where.and(notice.createdAt.lt(it)) }

        val q = condition.query?.trim().orEmpty()
        if (q.isNotEmpty()) {
            when (condition.target) {
                NoticeSearchTarget.TITLE ->
                    where.and(notice.title.containsIgnoreCase(q))
                NoticeSearchTarget.TITLE_CONTENT ->
                    where.and(
                        notice.title.containsIgnoreCase(q)
                            .or(notice.content.containsIgnoreCase(q))
                    )
            }
        }
        return where
    }

    private fun resolveSort(pageable: Pageable): Array<OrderSpecifier<*>> {
        if (pageable.sort.isUnsorted) {
            return arrayOf(notice.createdAt.desc(), notice.id.desc())
        }

        val orderSpecifiers = mutableListOf<OrderSpecifier<*>>()
        for (order in pageable.sort) {
            val direction = if (order.isAscending) Order.ASC else Order.DESC
            when (order.property) {
                "createdAt" -> orderSpecifiers += OrderSpecifier(direction, notice.createdAt)
                "id"        -> orderSpecifiers += OrderSpecifier(direction, notice.id)
                // 필요한 필드만 화이트리스트로 허용. 그 외는 무시.
            }
        }

        if (orderSpecifiers.isEmpty()) {
            // 지원되지 않는 정렬만 들어오면 기본 정렬로 대체
            return arrayOf(notice.createdAt.desc(), notice.id.desc())
        }
        return orderSpecifiers.toTypedArray()
    }

    override fun searchList(condition: NoticeSearch, pageable: Pageable): Page<NoticeListDto> {
        val where = buildWhere(condition)

        // EXISTS(첨부 유무)
        val hasAttachment = JPAExpressions
            .selectOne()
            .from(attachment)
            .where(attachment.notice.eq(notice))
            .exists()

        val content = query
            .select(
                Projections.constructor(
                    NoticeListDto::class.java,
                    notice.id,
                    notice.title,
                    hasAttachment,
                    notice.createdAt,
                    stat.viewCount.coalesce(0L),
                    notice.authorName
                )
            )
            .from(notice)
            .leftJoin(stat).on(stat.notice.eq(notice))
            .where(where)
            .orderBy(*resolveSort(pageable))
            .offset(pageable.offset)
            .limit(pageable.pageSize.toLong())
            .fetch()

        // count 쿼리는 정렬 불필요
        val total = query
            .select(notice.id.count())
            .from(notice)
            .where(where)
            .fetchOne() ?: 0L

        return PageImpl(content, pageable, total)
    }

}