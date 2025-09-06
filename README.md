### 제작자 
- 이름: 강한규
- 직무: 백엔드 개발자
- 기간: ~ 2025.09.06 10:00
- 관심사: 레거시 개선, 고성능 I/O, 실용적 리팩토링, 개발자 경험(DX) 향상

--- 

# Notice Service (공지사항 관리 REST API)
> “대용량 트래픽에서 읽기 효율과 운영 편의성을 모두 잡는 공지 플랫폼”

## 목차
- 개요
- 핵심 기능
- 아키텍처 & 설계 하이라이트
- 도메인 모델
- API 명세
- 검색/정렬/페이징 규칙
- 실행 방법
- 테스트 & 품질
- 확장/운영 시나리오
- 보안/컴플라이언스 메모
- 트러블슈팅 기록
- 미래 로드맵
- 회고

⸻

## 개요
- Spring Boot 기반의 공지사항 관리 REST API입니다.
- 요구사항을 넘어, 대용량 트래픽과 운영 현실(조회수 경쟁 갱신, 첨부 관리, N+1 위험)을 고려한 설계를 적용했습니다.
  - 언어/런타임: Kotlin, Java 21
  - 프레임워크: Spring Boot 3.5.5, Spring Data JPA(Hibernate 6), QueryDSL 5
  - DB: H2(in-memory) for test, RDBMS(MySQL/PostgreSQL 등) 구동 가능
  - 빌드: Gradle (멀티모듈)
  - 스토리지: S3로  확장

⸻

## 핵심 기능
- 공지 등록/수정/삭제/조회
- 검색: 제목, 제목+내용 / 기간: 등록일자(createdAt) 기준
- 첨부파일: 다건 업로드/삭제, 순서(seq) 관리
- 조회수 카운트: 쓰기 경합 최소화를 위한 통계 테이블 분리 및 비동기 증가

### 요구사항 체크리스트
- REST API
- Java/Kotlin (Kotlin 사용)
- Spring Boot
- Hibernate 가산점 (JPA + Hibernate)
- DB 제약 없음
- 단위/통합 테스트
- 대용량 트래픽 고려
- README에 핵심 전략/실행 방법 명시

⸻

## 아키텍처 & 설계 하이라이트

### 읽기-많음 최적화
- **Notice(공지)** 와 NoticeStat(조회수) 분리(1:1).
    - 상세 조회 시 읽기와 쓰기 경합 분리, 목록 조회는 LEFT JOIN으로 viewCount만 읽음.
- 목록 쿼리에서 첨부 유무는 EXISTS(subquery)로 계산 → 페이징 안전, 인덱스 친화.

### N+1 방지
- 목록은 DTO 프로젝션(QueryDSL)으로 필요한 컬럼만 선택.
- 상세의 첨부 목록에는 @BatchSize 등 배치 로딩 전략 사용 가능.

### 조회수 증가 전략
- 컨트롤러/서비스에서 이벤트 발행 → 비동기 리스너가 증가 처리.
- 트래픽이 더 커지면 Redis INCR → 주기적 배치 반영 구조로 전환.

### 운영 친화성
- 소프트 삭제: @SQLDelete + @Where(deleted=false)로 복구/감사 용이.
- 감사 필드: @CreatedDate / @LastModifiedDate / @CreatedBy / @LastModifiedBy.
- 검색 조건 모듈화: QueryDSL BooleanBuilder + 정렬 화이트리스트.

### 도메인 모델
```
+----------------+        1 : 1        +-----------------+
|   notice       |---------------------|   notice_stat   |
|----------------|                     |-----------------|
| id (PK)        |<--(PK=FK notice_id)-- notice_id (PK)  |
| title          |                     | view_count      |
| content (LOB)  |                     | last_viewed_at  |
| start_at..     |                     +-----------------+
| end_at..       |
| author_id/name |
| created_at ... |
| deleted (soft) |
+--------+-------+
|
1 : N |
v
+----------------------+
|  notice_attachment   |
|----------------------|
| id (PK)              |
| notice_id (FK)       |
| seq (display order)  |
| original_filename    |
| stored_key (e.g. S3) |
| size, content_type   |
| url (optional)       |
| created_at ...       |
+----------------------+
```

## API 명세
#### Base URL: /api/notices

###  공지 등록

> POST /api/notices (multipart/form-data)
- parts
  - payload: JSON (NoticeCreateRequest)
  - files: MultipartFile[] (optional)
```json
// payload
{
  "title": "공지 제목",
  "content": "공지 내용",
  "startAt": "2025-01-01T09:00:00",
  "endAt": null
}
```
> 201 Created → { "id": 123 }

### 공지 수정 (첨부 전체 교체 예시)
> PUT /api/notices/{id} (multipart/form-data)
- parts
  - payload: JSON (NoticeUpdateRequest)
  - files: MultipartFile[] (optional)
> 200 OK → { "id": 123 }
####  보완 할 부분 
- 실서비스라면 첨부 증분 추가/부분 삭제/순서 변경을 별도 API로 분리(아래 참고).

### 공지 삭제(소프트 삭제)
> DELETE /api/notices/{id}

> 204 No Content

### 공지 상세 조회
> GET /api/notices/{id}
```json
{
  "id": 123,
  "title": "공지 제목",
  "content": "본문...",
  "createdAt": "2025-09-06T09:24:48",
  "viewCount": 1042,
  "authorName": "관리자",
  "attachments": [
    {"id":1,"seq":1,"originalFilename":"file.png","url":null,"size":1280,"contentType":"image/png"}
  ]
}
```
> 200 OK

#### 통계 
- 내부적으로 조회수 증가 이벤트를 발행(비동기 반영).

### 공지 목록/검색
> GET /api/notices?query=hello&target=TITLE_CONTENT&from=2025-09-01&to=2025-09-06&page=0&size=20&sort=createdAt,desc

- query: 검색어
- target: TITLE | TITLE_CONTENT
- from, to: 등록일자(LocalDate, 포함/포함)
- sort: createdAt,id 허용(화이트리스트)
> 200 OK (Spring Page)

```json
{
  "content": [
    {
      "id": 1,
      "title": "hello title",
      "hasAttachment": true,
      "createdAt": "2025-09-06T09:27:24",
      "viewCount": 0,
      "authorName": "test"
    }
  ],
  "totalElements": 42,
  "totalPages": 3,
  "number": 0,
  "size": 20
}
```

⸻

## 검색/정렬/페이징 규칙
- 기간 기준: createdAt(등록일자). / 테스트/시간 고정이 필요하면 DateTimeProvider로 Auditing 시간을 주입.
- 페이징: page 0-base, size 기본 20.
- 정렬: 화이트리스트(createdAt, id)만 허용해 안전성 확보.
- 첨부 유무: EXISTS(select 1 from notice_attachment where notice_id = …).

⸻

## 실행 방법
- 사전 요구
  - Java 21
  - Gradle 8.x

> 로컬 실행 (in-memory DB)
```bash
./gradlew :app:api:bootRun -Dspring.profiles.active=local
```

#### (선택) 프로덕션 DB 예시 설정
- 설정 파일 추가 후 셋팅 : application-prod.yml 

⸻

## 테스트 & 품질
- 단위/통합 테스트: H2(in-memory) 기반 @DataJpaTest 및 SpringBootTest.
- QueryDSL 테스트: 동적 where, 기간/검색 조건, 페이징/정렬 검증.
  - 로깅:	
    - 개발: org.hibernate.SQL=DEBUG, orm.jdbc.bind=TRACE로 바인딩 값까지 추적.

⸻

## 확장/운영 시나리오
### 대용량 트래픽
   - 조회수: Redis INCR notice:{id}:views → 주기적 집계 배치로 notice_stat 반영.
   - 쿼리 최적화
   - 인덱스: notice(created_at), notice(title), notice_attachment(notice_id, seq)
   - N+1 회피: 목록은 DTO 프로젝션, 상세는 배치 로딩/필요 시 fetch join
   - 캐싱
   - 상세(읽기) 응답 캐시(단, 조회수 갱신은 eventual consistency 감수)
### 파일 저장
   - 실서비스는 S3 등 오브젝트 스토리지로 확장(서명 URL, 수명 주기, 바이러스 스캔).

### 장애/운영
- 소프트 삭제로 복구 용이.
- 감사 로그(작성자/수정자) 내장.
- 배치 실패 시 idemponent 설계(집계 구간/버전 키).

### 보안/컴플라이언스 메모
- 업로더 권한 검증(작성자/관리자 RBAC).
- 파일 확장자/Content-Type 검증, 사이즈 제한, 악성 파일 스캔(ClamAV 등) 고려.
- 응답에서 민감 정보 미노출(저자 ID는 내부 식별자, 외부엔 authorName만 노출).

⸻

#### 트러블슈팅 기록
- QueryDSL DTO 매핑 오류
  - 원인: Projections.constructor() 인자순서/개수가 DTO 생성자와 불일치
  - 조치: NoticeListDto(id, title, hasAttachment, createdAt, viewCount, authorName) 정확히 일치시켰음

- 테스트 검색 결과 0건
  - 원인: 기간 필터가 createdAt인데, Auditing으로 현재 시간이 들어가 테스트 데이터가 기간과 불일치
  - 조치: 테스트 기간을 now 기반으로 맞추거나, Auditing 시간 고정 DateTimeProvider 사용

- MockK ClassCastException (Object -> NoticeStat)
  - 원인: save(S entity): S 제네릭 반환 스텁에서 any() 매칭 실패
  - 조치: every { repo.save(any<NoticeStat>()) } returnsArgument 0 처럼 타입 명시

⸻

### 미래의 로드맵
- 첨부 부분 수정 API (추가/삭제/순서 변경)
- Redis 카운터 + 집계 배치 적용
- Testcontainers(MySQL/PostgreSQL) 통합 테스트
- S3 스토리지/서명 URL/보안 정책 연동
- 검색 고도화(Full-text: MySQL InnoDB FTS / PostgreSQL GIN)

⸻

### 회고 
- NoticeStat 분리: 공지 본문과 조회수의 변경 빈도가 다르기 때문에 테이블을 분리하면 락 경합/쓰기 확대를 줄이고, 목록/상세 읽기 성능을 유지할 수 있습니다.
- QueryDSL 채택: 동적 조건/정렬/프로젝션을 타입 안전하게 유지, 문자열 JPQL 대비 유지보수 비용 절감.
- 소프트 삭제: 운영/감사 요구사항에 대응, 실수/정책 변경에 유연.

- 잘 못한 것 (총 12시간 작업, 시간 부족) 
    - Redis 조회수 집계: 시간 부족으로 미구현. 실제 대용량 환경에서는 필수.
    - 첨부 증분 수정 API: 첨부 추가/삭제/순서 변경을 별도 API로 분리하는 게 운영에 유리. 시간 부족으로 전체 교체 API만 구현.
    - Testcontainers: MySQL/PostgreSQL 통합 테스트로 DB 종속성 최소화, H2와의 차이 검증 필요. 시간 부족으로 미구현.
    - S3 연동: 파일 저장소를 S3 등 오브젝트 스토리지로 확장, 서명 URL, 보안 정책 적용 필요. 시간 부족으로 미구현.
    - 검색 고도화: Full-text 검색(예: MySQL InnoDB FTS, PostgreSQL GIN) 적용하면 검색 품질 향상 가능. 시간 부족으로 미구현.
 
⸻




