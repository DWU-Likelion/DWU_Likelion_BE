# 공개 API 명세

기본 경로는 `/api/v1`입니다. 조회 성공 응답은 JSON이고, 목록 응답은 배열입니다. 선택 필터에 해당하는 행이 없으면 HTTP 200과 `[]`를 반환합니다.

| 메서드 | 경로 | 쿼리 파라미터 | 정렬 |
| --- | --- | --- | --- |
| GET | `/api/v1/generations` | 없음 | 최신 기수부터 |
| GET | `/api/v1/executives` | `generation` 선택, 양의 정수 | 최신 기수부터, 기수 내 `displayOrder` 오름차순 |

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

## 오류 응답

잘못된 필터 값에는 HTTP 400, 서버 내부 오류에는 HTTP 500을 반환합니다. HTTP 400의 예시는 다음과 같습니다.

```json
{
  "code": "INVALID_REQUEST",
  "message": "요청 파라미터를 확인해 주세요."
}
```

HTTP 500의 오류 코드는 `INTERNAL_SERVER_ERROR`입니다. Swagger UI에서 응답 스키마와 예시를 확인하고 필터를 입력해 요청할 수 있습니다.
