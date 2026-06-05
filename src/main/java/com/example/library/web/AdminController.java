package com.example.library.web;

import com.example.library.domain.Book;
import com.example.library.service.BookService;
import com.example.library.service.BorrowService;
import com.example.library.service.BusinessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;

@Controller
public class AdminController {
    private final WebAuth webAuth;
    private final BookService bookService;
    private final BorrowService borrowService;

    public AdminController(WebAuth webAuth, BookService bookService, BorrowService borrowService) {
        this.webAuth = webAuth;
        this.bookService = bookService;
        this.borrowService = borrowService;
    }

    @GetMapping("/admin/books/new")
    public String newBook(HttpSession session, Model model) {
        webAuth.requireAdmin(session);
        model.addAttribute("book", new Book());
        return "admin-book-form";
    }

    @PostMapping("/admin/books")
    public String addBook(Book book, HttpSession session, RedirectAttributes redirectAttributes) {
        webAuth.requireAdmin(session);
        try {
            bookService.add(book);
            redirectAttributes.addFlashAttribute("message", "图书上架成功");
            return "redirect:/admin/records";
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/admin/books/new";
        }
    }

    @GetMapping("/admin/records")
    public String records(HttpSession session, Model model) {
        webAuth.requireAdmin(session);
        model.addAttribute("records", borrowService.allRecords());
        model.addAttribute("books", bookService.list(null));
        return "admin-records";
    }
}
