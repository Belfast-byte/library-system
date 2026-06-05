package com.example.library.mapper;

import com.example.library.domain.Reader;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

public interface ReaderMapper {
    Reader findByStudentId(@Param("studentId") String studentId);

    Reader findById(@Param("readerId") Long readerId);
}
