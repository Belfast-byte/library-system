package com.example.library.web;

import com.example.library.service.BookService;
import com.example.library.service.BorrowService;
import com.example.library.service.BusinessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;

@Controller
public class ReaderController {
    private final WebAuth webAuth;
    private final BookService bookService;
    private final BorrowService borrowService;

    public ReaderController(WebAuth webAuth, BookService bookService, BorrowService borrowService) {
        this.webAuth = webAuth;
        this.bookService = bookService;
        this.borrowService = borrowService;
    }

    @GetMapping("/books")
    public String books(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            HttpSession session,
            Model model) {
        webAuth.requireReader(session);
        model.addAttribute("books",
                keyword == null || keyword.trim().isEmpty()
                        ? bookService.list(category)
                        : bookService.search(keyword));
        model.addAttribute("keyword", keyword);
        model.addAttribute("category", category);
        return "books";
    }

    @GetMapping("/books/{bookId}")
    public String detail(@PathVariable Long bookId, HttpSession session, Model model) {
        webAuth.requireReader(session);
        model.addAttribute("book", bookService.detail(bookId));
        return "book-detail";
    }

    @PostMapping("/borrow")
    public String borrow(
            @RequestParam Long bookId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        Long readerId = webAuth.requireReader(session);
        try {
            borrowService.borrow(readerId, bookId);
            redirectAttributes.addFlashAttribute("message", "借阅成功");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/books/" + bookId;
    }

    @PostMapping("/return")
    public String returnBook(
            @RequestParam Long bookId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        Long readerId = webAuth.requireReader(session);
        try {
            borrowService.returnBook(readerId, bookId);
            redirectAttributes.addFlashAttribute("message", "归还成功");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/records";
    }

    @GetMapping("/records")
    public String records(HttpSession session, Model model) {
        Long readerId = webAuth.requireReader(session);
        model.addAttribute("records", borrowService.myRecords(readerId));
        return "records";
    }
}
