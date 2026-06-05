package com.example.library.web;

import com.example.library.service.BusinessException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BusinessException.class)
    public String business(BusinessException ex, Model model) {
        model.addAttribute("error", ex.getMessage());
        return ex.getStatus() == 401 ? "login" : "error";
    }

    @ExceptionHandler(Exception.class)
    public String unexpected(Exception ex, Model model) {
        model.addAttribute("error", "服务暂不可用，请稍后重试");
        return "error";
    }
}
