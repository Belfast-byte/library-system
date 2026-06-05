package com.example.library.service;

import com.example.library.domain.Book;
import com.example.library.mapper.BookMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookService {
    private final BookMapper bookMapper;

    public BookService(BookMapper bookMapper) {
        this.bookMapper = bookMapper;
    }

    public List<Book> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return bookMapper.list(null);
        }
        return bookMapper.search(keyword.trim());
    }

    public List<Book> list(String category) {
        return bookMapper.list(category);
    }

    public Book detail(Long bookId) {
        Book book = bookMapper.findById(bookId);
        if (book == null) {
            throw new BusinessException("图书不存在", 404);
        }
        return book;
    }

    public Book add(Book book) {
        if (book.getTitle() == null || book.getTitle().trim().isEmpty()) {
            throw new BusinessException("书名不能为空");
        }
        if (book.getTotalStock() == null || book.getTotalStock() < 0) {
            throw new BusinessException("库存不能为负数");
        }
        book.setCurrentStock(book.getTotalStock());
        bookMapper.insert(book);
        return bookMapper.findById(book.getBookId());
    }
}
