package com.example.library.service;

import com.example.library.domain.Book;
import com.example.library.domain.BorrowRecord;
import com.example.library.domain.Reader;
import com.example.library.event.BorrowSucceededEvent;
import com.example.library.mapper.BookMapper;
import com.example.library.mapper.BorrowRecordMapper;
import com.example.library.mapper.ReaderMapper;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BorrowService {
    private static final int MAX_OPEN_BORROWS = 5;

    private final ReaderMapper readerMapper;
    private final BookMapper bookMapper;
    private final BorrowRecordMapper borrowRecordMapper;
    private final ApplicationEventPublisher eventPublisher;

    public BorrowService(
            ReaderMapper readerMapper,
            BookMapper bookMapper,
            BorrowRecordMapper borrowRecordMapper,
            ApplicationEventPublisher eventPublisher) {
        this.readerMapper = readerMapper;
        this.bookMapper = bookMapper;
        this.borrowRecordMapper = borrowRecordMapper;
        this.eventPublisher = eventPublisher;
    }

    @Transactional(rollbackFor = Exception.class)
    public BorrowRecord borrow(Long readerId, Long bookId) {
        try {
            Reader reader = readerMapper.findById(readerId);
            if (reader == null || reader.getStatus() == null || reader.getStatus() != 1) {
                throw new BusinessException("读者不存在或状态异常", 403);
            }
            Book book = bookMapper.findById(bookId);
            if (book == null) {
                throw new BusinessException("图书不存在", 404);
            }
            if (borrowRecordMapper.countOpenByReader(readerId) >= MAX_OPEN_BORROWS) {
                throw new BusinessException("当前借阅数量已达上限");
            }
            int updated = bookMapper.decreaseStockIfAvailable(bookId);
            if (updated == 0) {
                throw new BusinessException("库存不足");
            }

            BorrowRecord record = new BorrowRecord();
            record.setReaderId(readerId);
            record.setBookId(bookId);
            record.setDueDate(LocalDateTime.now().plusDays(30));
            borrowRecordMapper.insert(record);

            Book latest = bookMapper.findById(bookId);
            eventPublisher.publishEvent(new BorrowSucceededEvent(
                    readerId, bookId, record.getRecordId(), latest.getCurrentStock()));
            return borrowRecordMapper.findById(record.getRecordId());
        } catch (DataAccessException ex) {
            throw new BusinessException("服务暂不可用，请稍后重试", 500);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public BorrowRecord returnBook(Long readerId, Long bookId) {
        try {
            BorrowRecord record = borrowRecordMapper.findOpen(readerId, bookId);
            if (record == null) {
                throw new BusinessException("未找到待归还的借阅记录", 404);
            }
            borrowRecordMapper.markReturned(record.getRecordId());
            bookMapper.increaseStock(bookId);
            return borrowRecordMapper.findById(record.getRecordId());
        } catch (DataAccessException ex) {
            throw new BusinessException("服务暂不可用，请稍后重试", 500);
        }
    }

    public List<BorrowRecord> myRecords(Long readerId) {
        return borrowRecordMapper.listByReader(readerId);
    }

    public List<BorrowRecord> allRecords() {
        return borrowRecordMapper.listAll();
    }
}
