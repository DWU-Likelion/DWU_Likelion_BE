package com.dongduk.likelion.global.exception;

import com.dongduk.likelion.global.response.ApiError;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception exception, Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return super.handleExceptionInternal(exception, errorFor(status), headers, status, request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpectedException(Exception exception) {
        log.error("Unhandled API exception", exception);
        return ResponseEntity.internalServerError().body(errorFor(HttpStatus.INTERNAL_SERVER_ERROR));
    }

    private ApiError errorFor(HttpStatusCode status) {
        return switch (status.value()) {
            case 400 -> new ApiError("INVALID_REQUEST", "요청 파라미터를 확인해 주세요.");
            case 404 -> new ApiError("NOT_FOUND", "요청한 리소스를 찾을 수 없습니다.");
            case 500 -> new ApiError("INTERNAL_SERVER_ERROR", "서버 내부 오류가 발생했습니다.");
            default -> new ApiError("HTTP_" + status.value(), "요청을 처리할 수 없습니다.");
        };
    }
}
