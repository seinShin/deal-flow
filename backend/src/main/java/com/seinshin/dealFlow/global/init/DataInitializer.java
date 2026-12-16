package com.seinshin.dealFlow.global.init;

import com.seinshin.dealFlow.domain.user.entity.Role;
import com.seinshin.dealFlow.domain.user.entity.User;
import com.seinshin.dealFlow.domain.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 앱이 시작될 때 사용자가 한 명도 없으면 테스트 계정 3개를 만든다.
 * 개발용이다. 운영 환경에서는 application.yaml 에서 app.seed-users=false 로 끈다.
 *
 *   admin   / admin1234!    관리자
 *   manager / manager1234!  담당자
 *   viewer  / viewer1234!   조회자
 */
@Component
@ConditionalOnProperty(name = "app.seed-users", havingValue = "true", matchIfMissing = true)
public class DataInitializer implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.count() > 0) {
            return;
        }
        userRepository.save(User.create("admin", passwordEncoder.encode("admin1234!"), "이수진", "리스크관리팀", Role.ADMIN));
        userRepository.save(User.create("manager", passwordEncoder.encode("manager1234!"), "홍길동", "기업금융1팀", Role.MANAGER));
        userRepository.save(User.create("viewer", passwordEncoder.encode("viewer1234!"), "김민지", "기업금융2팀", Role.VIEWER));
        log.info("테스트 계정 3개를 만들었습니다: admin, manager, viewer");
    }
}
