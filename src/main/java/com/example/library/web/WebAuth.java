package com.example.library.web;

import com.example.library.security.TokenPayload;
import com.example.library.security.TokenService;
import com.example.library.service.BusinessException;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpSession;

@Component
public class WebAuth {
    public static final String TOKEN = "token";
    public static final String DISPLAY_NAME = "displayName";
    public static final String ROLE = "role";

    private final TokenService tokenService;

    public WebAuth(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    public Long requireReader(HttpSession session) {
        return requireRole(session, "reader");
    }

    public Long requireAdmin(HttpSession session) {
        return requireRole(session, "admin");
    }

    private Long requireRole(HttpSession session, String role) {
        Object token = session.getAttribute(TOKEN);
        if (!(token instanceof String)) {
            throw new BusinessException("请先登录", 401);
        }
        TokenPayload payload;
        try {
            payload = tokenService.verify((String) token);
        } catch (SecurityException ex) {
            session.invalidate();
            throw new BusinessException("登录已失效，请重新登录", 401);
        }
        if (!role.equals(payload.getRole())) {
            throw new BusinessException("无权限执行该操作", 403);
        }
        return payload.getUserId();
    }
}
