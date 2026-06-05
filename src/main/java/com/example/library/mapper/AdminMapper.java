package com.example.library.mapper;

import com.example.library.domain.Admin;
import org.apache.ibatis.annotations.Param;

public interface AdminMapper {
    Admin findByUsername(@Param("username") String username);
}
