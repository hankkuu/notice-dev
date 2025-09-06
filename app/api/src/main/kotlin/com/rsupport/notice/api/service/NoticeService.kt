package com.rsupport.notice.api.service

import com.rsupport.notice.api.controller.model.NoticeCreateRequest
import com.rsupport.notice.api.controller.model.NoticeDetailDto
import com.rsupport.notice.api.controller.model.NoticeUpdateRequest
import com.rsupport.notice.api.controller.model.toDetailDto
import com.rsupport.notice.api.service.event.model.NoticeViewedEvent
import com.rsupport.notice.api.service.port.NoticeCommandPort
import com.rsupport.notice.api.service.port.NoticeQueryPort
import com.rsupport.notice.domain.Notice
import com.rsupport.notice.domain.NoticeAttachment
import com.rsupport.notice.domain.NoticeStat
import com.rsupport.notice.domain.search.NoticeListDto
import com.rsupport.notice.domain.search.NoticeSearch
import com.rsupport.notice.file.port.FilePort
import com.rsupport.notice.persistence.jpa.repository.NoticeRepository
import com.rsupport.notice.persistence.jpa.repository.NoticeStatRepository
import com.rsupport.notice.response.PageResponse
import com.rsupport.notice.util.annotation.ApplicationService
import org.springframework.context.ApplicationEventPublisher
import org.springframework.data.domain.Pageable
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile

@ApplicationService
class NoticeService(
    private val noticeRepository: NoticeRepository,
    private val noticeStatRepository: NoticeStatRepository,
    private val filePort: FilePort,
    private val publisher: ApplicationEventPublisher
) : NoticeCommandPort, NoticeQueryPort {

    @Transactional
    override fun getDetail(id: Long, increaseView: Boolean): NoticeDetailDto {
        val n: Notice = noticeRepository.findById(id).orElseThrow()
        val view = noticeStatRepository.findByNoticeId(id)?.viewCount ?: 0L
        if (increaseView) publisher.publishEvent(NoticeViewedEvent(id))
        return n.toDetailDto(viewCount = view, attachments = n.attachments)
    }

    @Transactional
    override fun search(cond: NoticeSearch, pageable: Pageable): PageResponse<NoticeListDto> {
        val content = noticeRepository.searchList(cond, pageable)
        return PageResponse.of(content)
    }


    @Transactional
    override fun create(req: NoticeCreateRequest, files: List<MultipartFile>): Long {
        val notice = Notice.of(
            title = req.title,
            content = req.content,
            startAt = req.startAt,
            endAt = req.endAt,
            authorName = req.createdBy,
        )

        val s3Files = filePort.upload(files)
        s3Files.forEachIndexed { index, s3File ->
            notice.addAttachment(
                NoticeAttachment(
                    seq = index + 1,
                    originalFilename = s3File.fileName,
                    storedKey = s3File.s3Key,
                    contentType = s3File.contentType,
                    size = s3File.fileSize,
                    url = s3File.s3Url,
                )
            )
        }

        noticeRepository.save(notice)
        // 조회수 0으로 초기화(1:1 키 공유)
        noticeStatRepository.save(NoticeStat(notice = notice, viewCount = 0))
        return notice.id
    }


    @Transactional
    override fun update(id: Long, req: NoticeUpdateRequest, files: List<MultipartFile>): Long {
        val notice = noticeRepository.findById(id).orElseThrow()
        notice.validateWriter(updatedBy = req.updatedBy) // 작성자 검증

        notice.title = req.title
        notice.content = req.content
        notice.startAt = req.startAt
        notice.endAt = req.endAt

        // 간단하게 전체 교체 전략(고도화: 부분 추가/삭제 API)
        notice.attachments.toList().forEach { notice.removeAttachment(it) }
        val s3Files = filePort.upload(files)
        s3Files.forEachIndexed { index, s3File ->
            notice.addAttachment(
                NoticeAttachment(
                    seq = index + 1,
                    originalFilename = s3File.fileName,
                    storedKey = s3File.s3Key,
                    contentType = s3File.contentType,
                    size = s3File.fileSize,
                    url = s3File.s3Url,
                )
            )
        }

        return id
    }

    @Transactional
    override fun delete(id: Long) {
        // @SQLDelete 로 soft delete
        noticeRepository.deleteById(id)
    }


}