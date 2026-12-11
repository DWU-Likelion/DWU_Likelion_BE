package com.dongduk.likelion.global.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(title = "동덕여대 멋쟁이사자처럼 API", version = "v1",
        description = "동덕여대 멋쟁이사자처럼 공식 홈페이지의 공개 조회 API입니다."))
public class OpenApiConfig {
}
