package com.seinshin.dealFlow.domain.user.entity;


import com.seinshin.dealFlow.global.entity.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;


/**
 * 사용자. 테이블 이름을 users 로 둔 이유: user 는 DB에 따라 예약어라 에러가 날 수 있다.
 * password 에는 원문이 아니라 BCrypt로 암호화한 값만 저장한다.
 */
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "users")
public class User extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "login_id", nullable = false, unique = true, length = 50)
    private String loginId;

    @Column(nullable = false, length = 100)
    private String password;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(length = 50)
    private String department;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    /** encodedPassword: 반드시 PasswordEncoder로 암호화한 값을 넘길 것 */
    public static User create(String loginId, String encodedPassword, String name, String department, Role role) {
        User user = new User();
        user.loginId = loginId;
        user.password = encodedPassword;
        user.name = name;
        user.department = department;
        user.role = role;
        return user;
    }
}
