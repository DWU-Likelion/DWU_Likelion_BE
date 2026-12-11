package com.dongduk.likelion.global.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record ApiError(
        @Schema(description = "오류 코드", example = "INVALID_REQUEST") String code,
        @Schema(description = "사용자에게 표시할 메시지", example = "요청 파라미터를 확인해 주세요.") String message
) {
    public static final String INVALID_REQUEST_EXAMPLE =
            "{\"code\":\"INVALID_REQUEST\",\"message\":\"요청 파라미터를 확인해 주세요.\"}";
    public static final String SERVER_ERROR_EXAMPLE =
            "{\"code\":\"INTERNAL_SERVER_ERROR\",\"message\":\"서버 내부 오류가 발생했습니다.\"}";
}
