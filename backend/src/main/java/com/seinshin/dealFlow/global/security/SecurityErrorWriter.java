package com.seinshin.dealFlow.global.security;


import com.seinshin.dealFlow.global.error.ErrorCode;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Security 필터 단계에서 난 에러(401/403)를 기존 에러 형식 { code, message, fieldErrors } 로 쓴다.
 * 필터 단계는 컨트롤러보다 앞이라 GlobalExceptionHandler가 잡지 못해서 직접 써 줘야 한다.
 * (메시지는 ErrorCode에 있는 고정 문구라 따옴표 등 특수문자가 없다)
 */
public class SecurityErrorWriter {

    private SecurityErrorWriter() {
    }

    static void write(HttpServletResponse response, ErrorCode code) throws IOException {
        response.setStatus(code.getStatus().value());
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(
                "{\"code\":\"" + code.name() + "\",\"message\":\"" + code.getMessage() + "\",\"fieldErrors\":[]}"
        );
    }
}
