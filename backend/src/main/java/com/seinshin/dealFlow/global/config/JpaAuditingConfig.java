package com.seinshin.dealFlow.global.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;


/**
 * JPA Auditing 켜기 (BaseTimeEntity의 createdAt/updatedAt 자동 기록).
 *
 * Application 클래스에 직접 붙이지 않고 별도 설정으로 둔 이유:
 * 나중에 Controller만 테스트(@WebMvcTest)할 때 JPA 관련 에러(JPA metamodel must not be empty)가 나지 않게 하려고.
 * 테스트 시에는 JPA 빈을 생성하지 않음
 */

@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
}
