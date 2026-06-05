package com.example.library.web;

import com.example.library.domain.Book;
import com.example.library.security.TokenPayload;
import com.example.library.security.TokenService;
import com.example.library.service.AuthService;
import com.example.library.service.BookService;
import com.example.library.service.BorrowService;
import com.example.library.service.BusinessException;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {
    private final AuthService authService;
    private final BookService bookService;
    private final BorrowService borrowService;
    private final TokenService tokenService;

    public ApiController(AuthService authService, BookService bookService, BorrowService borrowService, TokenService tokenService) {
        this.authService = authService;
        this.bookService = bookService;
        this.borrowService = borrowService;
        this.tokenService = tokenService;
    }

    @PostMapping("/login/reader")
    public ApiResponse<?> readerLogin(@RequestBody Map<String, String> body) {
        return ApiResponse.ok(authService.readerLogin(body.get("studentId"), body.get("password")));
    }

    @PostMapping("/login/admin")
    public ApiResponse<?> adminLogin(@RequestBody Map<String, String> body) {
        return ApiResponse.ok(authService.adminLogin(body.get("username"), body.get("password")));
    }

    @GetMapping("/books/search")
    public ApiResponse<?> search(@RequestParam(defaultValue = "") String keyword, @RequestHeader("Authorization") String auth) {
        require(auth, "reader");
        return ApiResponse.ok(bookService.search(keyword));
    }

    @PostMapping("/borrow")
    public ApiResponse<?> borrow(@RequestBody Map<String, Long> body, @RequestHeader("Authorization") String auth) {
        TokenPayload payload = require(auth, "reader");
        return ApiResponse.ok(borrowService.borrow(payload.getUserId(), body.get("bookId")));
    }

    @PostMapping("/return")
    public ApiResponse<?> returnBook(@RequestBody Map<String, Long> body, @RequestHeader("Authorization") String auth) {
        TokenPayload payload = require(auth, "reader");
        return ApiResponse.ok(borrowService.returnBook(payload.getUserId(), body.get("bookId")));
    }

    @PostMapping("/books")
    public ApiResponse<?> addBook(@RequestBody Book book, @RequestHeader("Authorization") String auth) {
        require(auth, "admin");
        return ApiResponse.ok(bookService.add(book));
    }

    @ExceptionHandler(BusinessException.class)
    public ApiResponse<?> business(BusinessException ex) {
        return ApiResponse.fail(ex.getStatus(), ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ApiResponse<?> unexpected(Exception ex) {
        return ApiResponse.fail(500, "服务暂不可用，请稍后重试");
    }

    private TokenPayload require(String auth, String role) {
        if (auth == null || !auth.startsWith("Bearer ")) {
            throw new BusinessException("请先登录", 401);
        }
        TokenPayload payload;
        try {
            payload = tokenService.verify(auth.substring("Bearer ".length()));
        } catch (SecurityException ex) {
            throw new BusinessException("Token无效", 401);
        }
        if (!role.equals(payload.getRole())) {
            throw new BusinessException("无权限执行该操作", 403);
        }
        return payload;
    }
}
