package com.example.library.mapper;

import com.example.library.domain.BorrowRecord;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface BorrowRecordMapper {
    int countOpenByReader(@Param("readerId") Long readerId);

    int insert(BorrowRecord record);

    BorrowRecord findById(@Param("recordId") Long recordId);

    BorrowRecord findOpen(@Param("readerId") Long readerId, @Param("bookId") Long bookId);

    int markReturned(@Param("recordId") Long recordId);

    List<BorrowRecord> listByReader(@Param("readerId") Long readerId);

    List<BorrowRecord> listAll();
}
