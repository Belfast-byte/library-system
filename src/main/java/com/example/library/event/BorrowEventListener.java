package com.example.library.event;

import com.example.library.mapper.EventLogMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class BorrowEventListener {
    private static final Logger log = LoggerFactory.getLogger(BorrowEventListener.class);
    private final EventLogMapper eventLogMapper;

    public BorrowEventListener(EventLogMapper eventLogMapper) {
        this.eventLogMapper = eventLogMapper;
    }

    @EventListener
    public void writeBorrowLog(BorrowSucceededEvent event) {
        String payload = String.format(
                "{\"readerId\":%d,\"bookId\":%d,\"recordId\":%d,\"remainingStock\":%d}",
                event.getReaderId(), event.getBookId(), event.getRecordId(), event.getRemainingStock());
        eventLogMapper.insert("BorrowSucceededEvent", payload);
    }

    @EventListener
    public void warnLowStock(BorrowSucceededEvent event) {
        if (event.getRemainingStock() != null && event.getRemainingStock() <= 1) {
            log.warn("库存预警: bookId={}, remaining={}", event.getBookId(), event.getRemainingStock());
        }
    }
}
