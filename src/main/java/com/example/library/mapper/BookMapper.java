package com.example.library.mapper;

import com.example.library.domain.Book;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface BookMapper {
    List<Book> search(@Param("keyword") String keyword);

    List<Book> list(@Param("category") String category);

    Book findById(@Param("bookId") Long bookId);

    int insert(Book book);

    int decreaseStockIfAvailable(@Param("bookId") Long bookId);

    int increaseStock(@Param("bookId") Long bookId);
}
