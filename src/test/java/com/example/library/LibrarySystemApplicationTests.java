package com.example.library;

import com.example.library.domain.Book;
import com.example.library.domain.BorrowRecord;
import com.example.library.mapper.EventLogMapper;
import com.example.library.service.AuthService;
import com.example.library.service.BookService;
import com.example.library.service.BorrowService;
import com.example.library.service.BusinessException;
import com.example.library.service.LoginResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class LibrarySystemApplicationTests {
    @Autowired
    AuthService authService;

    @Autowired
    BookService bookService;

    @Autowired
    BorrowService borrowService;

    @Autowired
    EventLogMapper eventLogMapper;

    @Test
    void readerLoginReturnsToken() {
        LoginResult result = authService.readerLogin("20260001", "123456");
        assertNotNull(result.getToken());
        assertEquals("reader", result.getRole());
    }

    @Test
    void wrongPasswordIsRejected() {
        assertThrows(BusinessException.class, () -> authService.readerLogin("20260001", "bad"));
    }

    @Test
    void sqlInjectionKeywordDoesNotReturnAllRows() {
        assertTrue(bookService.search("' OR 1=1 --").isEmpty());
    }

    @Test
    void borrowDecreasesStockAndWritesEventLog() {
        Book before = bookService.detail(1L);
        BorrowRecord record = borrowService.borrow(1L, 1L);
        Book after = bookService.detail(1L);

        assertEquals(0, record.getStatus());
        assertEquals(before.getCurrentStock() - 1, after.getCurrentStock());
        assertFalse(eventLogMapper.listRecent(10).isEmpty());
    }

    @Test
    void cannotBorrowWhenStockIsEmpty() {
        borrowService.borrow(1L, 4L);
        BusinessException ex = assertThrows(BusinessException.class, () -> borrowService.borrow(1L, 4L));
        assertEquals("库存不足", ex.getMessage());
        assertEquals(0, bookService.detail(4L).getCurrentStock());
    }
}
