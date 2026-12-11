# 공개 API 명세

기본 경로는 `/api/v1`입니다. 조회 성공 응답은 JSON입니다. 프로젝트 목록은 페이지 객체를 반환하며, 나머지 목록은 배열을 반환합니다. 결과가 없으면 HTTP 200과 빈 배열 또는 빈 `content`를 반환합니다.

| 메서드 | 경로 | 쿼리 파라미터 | 정렬 |
| --- | --- | --- | --- |
| GET | `/api/v1/generations` | 없음 | 최신 기수부터 |
| GET | `/api/v1/executives` | `generation` 선택, 양의 정수 | 최신 기수부터, 기수 내 `displayOrder` 오름차순 |
| GET | `/api/v1/events` | 없음 | 개최일 내림차순, 미정이면 마지막, 동률은 ID 내림차순 |
| GET | `/api/v1/projects` | `page`, `size`, `generation`, `eventId`, `awarded` | 최신 기수부터, 기수 내 ID 내림차순 |
| GET | `/api/v1/projects/{id}` | 없음 | 팀원·이미지는 표시 순서 오름차순 |
| GET | `/api/v1/activity-categories` | 없음 | 카테고리 표시 순서 오름차순 |
| GET | `/api/v1/activities` | `category`, `generation` 선택 | 기수 내림차순, 카테고리와 활동 표시 순서 오름차순 |
| GET | `/api/v1/activities/{id}` | 없음 | 이미지는 표시 순서 오름차순 |

## 기수 목록

```json
[
  {"id": 3, "number": 14, "year": 2026},
  {"id": 2, "number": 13, "year": 2025},
  {"id": 1, "number": 12, "year": 2024}
]
```

`number`가 화면에 표시하는 기수 번호이며 운영진 필터에 이 값을 사용합니다.

## 운영진 목록

`GET /api/v1/executives?generation=14`는 14기 운영진 7명을 반환합니다. `generation`을 생략하면 전체를 조회합니다. 아래는 14기 응답의 첫 항목입니다.

```json
{
  "id": 1,
  "name": "김하희",
  "generation": 14,
  "track": "FE",
  "position": "PRESIDENT",
  "trackLeader": true,
  "roleLabel": "대표 · FE 파트장",
  "profileImageUrl": null,
  "displayOrder": 1
}
```

`track`은 `BE`, `FE`, `PD` 중 하나입니다. `position`은 `PRESIDENT`, `VICE_PRESIDENT`, `MEMBER` 중 하나이고, 파트장 겸임은 `trackLeader`로 표시합니다. 화면에는 `roleLabel`을 그대로 사용할 수 있습니다. 사진이 없으면 `profileImageUrl`은 `null`입니다.

## 행사 목록

행사 응답에는 `id`, `name`, `eventType`, `heldAt`가 포함됩니다. 날짜는 ISO 8601의 `YYYY-MM-DD` 형식이며 미정이면 `null`입니다. 프로젝트 목록을 행사별로 필터링하려면 여기서 받은 `id`를 `eventId`에 전달합니다.

## 프로젝트 목록

필터는 함께 적용됩니다. 예를 들어 `GET /api/v1/projects?page=0&size=9&generation=14&eventId=1&awarded=true`는 해당 기수와 행사에서 실제 수상한 프로젝트만 조회합니다.

| 파라미터 | 의미 |
| --- | --- |
| `page` | 0부터 시작하는 페이지 번호, 기본 0 |
| `size` | 페이지당 1~50개, 기본 9 |
| `generation` | 기수 번호, 선택 |
| `eventId` | 행사 ID, 선택 |
| `awarded` | 실제 수상 여부 `true` 또는 `false`, 선택 |

```json
{
  "content": [
    {
      "id": 1,
      "teamName": "예시 팀",
      "serviceName": "예시 서비스",
      "generation": 14,
      "eventName": "중앙 해커톤",
      "summary": "서비스 요약",
      "awarded": true,
      "awards": [{"awardType": "EXCELLENCE", "awardName": "우수상"}],
      "thumbnailUrl": "https://example.com/slide-1.webp",
      "pptImages": ["https://example.com/slide-1.webp", "https://example.com/slide-2.webp"],
      "totalSlides": 2
    }
  ],
  "page": 0,
  "size": 9,
  "totalElements": 1,
  "totalPages": 1,
  "first": true,
  "last": true
}
```

`awards`에는 수상과 진출 기록이 모두 포함됩니다. 실제 수상이 하나라도 있으면 `awarded`는 `true`이며, 본선 진출만 했거나 기록이 비어 있으면 `false`입니다.

## 프로젝트 상세

`GET /api/v1/projects/{id}`는 목록 항목의 필드와 아래 필드를 함께 반환합니다.

| 필드 | 형식 |
| --- | --- |
| `description` | 상세 소개 문자열 또는 `null` |
| `members` | 팀원 이름 문자열 배열 |
| `projectPhotos` | 프로젝트 사진 URL 문자열 배열 |
| `presentationFileUrl` | 발표 원본 URL 또는 `null` |
| `presentationFileType` | `PPT`, `PPTX`, `PDF` 또는 `null` |

목록과 상세에서 `thumbnailUrl`은 첫 슬라이드 URL입니다. 슬라이드가 없으면 `thumbnailUrl`은 `null`, `pptImages`는 `[]`, `totalSlides`는 `0`입니다. 슬라이드 이동은 최초 응답의 배열을 사용합니다.

## 활동 카테고리

`GET /api/v1/activity-categories`의 각 항목에는 `id`, `code`, `name`, `displayOrder`가 있습니다. 프론트엔드는 응답 순서대로 버튼을 표시하고, 선택한 버튼의 `code`를 목록 API에 전달합니다.

## 활동 목록 및 상세

예를 들어 `GET /api/v1/activities?category=OT&generation=14`는 14기 OT 활동을 모두 반환합니다. `category`는 카테고리 목록에서 받은 코드이며, `generation`은 양의 정수입니다. 카테고리에 활동이 없으면 `[]`입니다. 기수를 지정하지 않은 활동은 전체 목록의 마지막에 표시하며, 기수 필터를 사용하면 해당 기수의 활동만 반환합니다.

```json
[
  {
    "id": 1,
    "categoryCode": "OT",
    "categoryName": "OT",
    "generation": 14,
    "title": "동덕 멋사 OT",
    "description": "활동 설명 예시",
    "activityDate": null,
    "displayMonth": 3,
    "displayOrder": 1,
    "thumbnailUrl": "https://example.com/ot.webp",
    "images": [
      {"id": 1, "imageUrl": "https://example.com/ot.webp", "altText": null, "displayOrder": 1}
    ]
  }
]
```

`activityDate`는 날짜 문자열 또는 `null`입니다. `displayMonth`는 1~12 사이의 정수 또는 `null`이며, 화면에는 프론트엔드에서 `3월`처럼 표시합니다. 대표 이미지 URL은 `thumbnailUrl`입니다. 이미지가 없으면 `thumbnailUrl`은 `null`, `images`는 `[]`입니다.

상세 응답의 필드는 `id`, `category`, `generation`, `title`, `description`, `activityDate`, `displayMonth`, `images`입니다. `category`는 카테고리 목록과 같은 객체이며, `images`는 목록과 같은 형식으로 정렬됩니다.

## 오류 응답

잘못된 필터 값에는 HTTP 400, 서버 내부 오류에는 HTTP 500을 반환합니다. HTTP 400의 예시는 다음과 같습니다.

```json
{
  "code": "INVALID_REQUEST",
  "message": "요청 파라미터를 확인해 주세요."
}
```

존재하지 않는 프로젝트나 활동의 상세 요청에는 HTTP 404와 `NOT_FOUND`를 반환합니다. HTTP 500의 오류 코드는 `INTERNAL_SERVER_ERROR`입니다. Swagger UI에서 응답 스키마와 예시를 확인하고 필터를 입력해 요청할 수 있습니다.
