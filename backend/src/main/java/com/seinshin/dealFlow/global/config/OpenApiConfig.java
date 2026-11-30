package com.seinshin.dealFlow.global.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


/**
 * Swagger(API 문서) 기본 정보.
 * 실행 후 http://localhost:8080/swagger-ui.html 에서 확인.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI().info(new Info()
                .title("deal-flow API")
                .description("투자/대출 딜 관리 시스템 API")
                .version("v1")
        );
    }
}
