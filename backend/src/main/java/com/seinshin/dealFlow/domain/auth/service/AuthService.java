package com.seinshin.dealFlow.domain.auth.service;



import com.seinshin.dealFlow.domain.auth.dto.LoginRequest;
import com.seinshin.dealFlow.domain.auth.dto.LoginResponse;
import com.seinshin.dealFlow.domain.auth.dto.UserInfo;
import com.seinshin.dealFlow.domain.user.entity.User;
import com.seinshin.dealFlow.domain.user.repository.UserRepository;
import com.seinshin.dealFlow.global.error.BusinessException;
import com.seinshin.dealFlow.global.error.ErrorCode;
import com.seinshin.dealFlow.global.security.JwtProvider;
import com.seinshin.dealFlow.global.security.LoginUser;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;


    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtProvider jwtProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtProvider = jwtProvider;
    }

    /**
     * 아이디가 없을 때와 비밀번호가 틀렸을 때 같은 에러를 낸다.
     * 다르게 알려 주면 "이 아이디는 존재한다"는 정보가 새어 나간다.
     */
    public LoginResponse login(LoginRequest req){
        User user = userRepository.findByLoginId(req.loginId())
                .filter(u -> passwordEncoder.matches(req.password(), u.getPassword()))
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_CREDENTIALS));
        LoginUser loginUser = new LoginUser(user.getId(), user.getLoginId(), user.getName(), user.getRole());
        String token = jwtProvider.createToken(loginUser);
        return new LoginResponse(token, "Bearer", jwtProvider.getExpirationSeconds(), UserInfo.from(user));
    }

    /** 새로고침 후 "지금 로그인한 사람" 정보를 다시 불러올 때 남아있는 토큰에서 추출한 id로 재조회*/
    public UserInfo me(Long userId){
        return userRepository.findById(userId)
                .map(UserInfo::from)
                .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED));
    }

}
