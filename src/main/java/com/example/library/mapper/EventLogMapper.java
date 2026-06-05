package com.example.library.mapper;

import com.example.library.domain.EventLog;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface EventLogMapper {
    int insert(@Param("eventType") String eventType, @Param("payload") String payload);

    List<EventLog> listRecent(@Param("limit") int limit);
}
