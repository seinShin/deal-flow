package com.seinshin.dealFlow.global.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


/**
 * Swagger(API 문서) 기본 정보.
 * 실행 후 http://localhost:8080/swagger-ui.html 에서 확인.
 *
 * 2단계: 오른쪽 위 [Authorize] 버튼에 로그인으로 받은 토큰을 넣으면
 * 이후 모든 요청에 Authorization: Bearer 토큰 헤더가 붙는다.
 */
@Configuration
public class OpenApiConfig {

    private static final String BEARER = "bearerAuth";

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("deal-flow API")
                        .description("투자·대출 딜 관리 시스템 API")
                        .version("v1"))
                .components(new Components().addSecuritySchemes(BEARER,
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER));
    }
}
