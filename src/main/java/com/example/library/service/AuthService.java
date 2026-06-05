package com.example.library.service;

import com.example.library.domain.Admin;
import com.example.library.domain.Reader;
import com.example.library.mapper.AdminMapper;
import com.example.library.mapper.ReaderMapper;
import com.example.library.security.PasswordUtil;
import com.example.library.security.TokenService;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final ReaderMapper readerMapper;
    private final AdminMapper adminMapper;
    private final TokenService tokenService;

    public AuthService(ReaderMapper readerMapper, AdminMapper adminMapper, TokenService tokenService) {
        this.readerMapper = readerMapper;
        this.adminMapper = adminMapper;
        this.tokenService = tokenService;
    }

    public LoginResult readerLogin(String studentId, String password) {
        Reader reader = readerMapper.findByStudentId(studentId);
        if (reader == null || !reader.getPassword().equals(PasswordUtil.sha256WithSalt(password, reader.getSalt()))) {
            throw new BusinessException("学号或密码错误", 401);
        }
        if (reader.getStatus() == null || reader.getStatus() != 1) {
            throw new BusinessException("账号已被禁用", 403);
        }
        return new LoginResult(tokenService.issue(reader.getReaderId(), "reader"), reader.getName(), "reader");
    }

    public LoginResult adminLogin(String username, String password) {
        Admin admin = adminMapper.findByUsername(username);
        if (admin == null || !admin.getPassword().equals(PasswordUtil.sha256WithSalt(password, admin.getSalt()))) {
            throw new BusinessException("管理员账号或密码错误", 401);
        }
        return new LoginResult(tokenService.issue(admin.getAdminId(), "admin"), admin.getUsername(), "admin");
    }
}
