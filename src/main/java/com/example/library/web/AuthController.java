package com.example.library.web;

import com.example.library.service.AuthService;
import com.example.library.service.BusinessException;
import com.example.library.service.LoginResult;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpSession;

@Controller
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping({"/", "/login"})
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String readerLogin(
            @RequestParam String studentId,
            @RequestParam String password,
            HttpSession session,
            Model model) {
        try {
            LoginResult result = authService.readerLogin(studentId, password);
            saveLogin(session, result);
            return "redirect:/books";
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return "login";
        }
    }

    @GetMapping("/admin/login")
    public String adminLoginPage() {
        return "admin-login";
    }

    @PostMapping("/admin/login")
    public String adminLogin(
            @RequestParam String username,
            @RequestParam String password,
            HttpSession session,
            Model model) {
        try {
            LoginResult result = authService.adminLogin(username, password);
            saveLogin(session, result);
            return "redirect:/admin/records";
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return "admin-login";
        }
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    private void saveLogin(HttpSession session, LoginResult result) {
        session.setAttribute(WebAuth.TOKEN, result.getToken());
        session.setAttribute(WebAuth.DISPLAY_NAME, result.getDisplayName());
        session.setAttribute(WebAuth.ROLE, result.getRole());
    }
}
