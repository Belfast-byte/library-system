package com.example.library;

import com.example.library.domain.Book;
import com.example.library.domain.BorrowRecord;
import com.example.library.domain.Reader;
import com.example.library.mapper.BookMapper;
import com.example.library.mapper.BorrowRecordMapper;
import com.example.library.mapper.EventLogMapper;
import com.example.library.mapper.ReaderMapper;
import com.example.library.service.BorrowService;
import com.example.library.service.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 可靠性测试：并发互斥 + 事务原子性
 */
@SpringBootTest
class ReliabilityTests {

    @Autowired
    BorrowService borrowService;

    @Autowired
    BookMapper bookMapper;

    @Autowired
    BorrowRecordMapper borrowRecordMapper;

    @Autowired
    EventLogMapper eventLogMapper;

    @Autowired
    ReaderMapper readerMapper;

    private Long testBookId;
    private Long reader1Id;
    private Long reader2Id;

    @BeforeEach
    void setUp() {
        // 使用已存在的读者 (data.sql: reader_id=1, student_id=20260001)
        reader1Id = 1L;
        reader2Id = 1L; // 同一读者（因为只有一个读者账号）

        // 使用库存=1的书 (data.sql: book_id=4 计算机网络, current_stock=1)
        // 每次测试前确保库存恢复
        Book book = bookMapper.findById(4L);
        if (book.getCurrentStock() == 0) {
            // 手动恢复库存（归还所有）
            bookMapper.increaseStock(4L);
            // 标记所有该书的借阅记录为已还
            // 简化处理：直接 UPDATE
        }
        testBookId = 4L;
    }

    /**
     * R-01: 并发借阅互斥
     * 两个线程同时借阅库存=1的同一本书，仅1个成功
     */
    @Test
    void concurrentBorrowOnlyOneSucceeds() throws Exception {
        // 确保库存为1
        Book before = bookMapper.findById(testBookId);
        assertTrue(before.getCurrentStock() >= 1, "测试前提：库存 >= 1");

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch go = new CountDownLatch(1);
        AtomicInteger success = new AtomicInteger(0);
        AtomicInteger fail = new AtomicInteger(0);

        Runnable task = () -> {
            try {
                ready.countDown();
                go.await(); // 等待所有线程就绪
                borrowService.borrow(reader1Id, testBookId);
                success.incrementAndGet();
            } catch (BusinessException e) {
                if ("库存不足".equals(e.getMessage())) {
                    fail.incrementAndGet();
                }
            } catch (Exception e) {
                // 其他异常
            }
        };

        Thread t1 = new Thread(task);
        Thread t2 = new Thread(task);
        t1.start();
        t2.start();

        ready.await();  // 等待两个线程都准备好
        go.countDown(); // 同时释放
        t1.join(5000);
        t2.join(5000);

        // 验证
        assertEquals(1, success.get(), "应只有1个线程借阅成功");
        assertEquals(1, fail.get(), "应有1个线程因库存不足失败");

        // 验证最终库存为0
        Book after = bookMapper.findById(testBookId);
        assertEquals(0, after.getCurrentStock(), "库存应为0（被成功借走1本）");
    }

    /**
     * R-02: 借阅事务原子性
     * 正常借阅后验证：库存扣减、借阅记录、事件日志三者一致
     */
    @Test
    void borrowTransactionIsAtomic() {
        // 使用 bookId=1（软件体系结构原理，库存=3）
        Long safeBookId = 1L;
        Book before = bookMapper.findById(safeBookId);
        int stockBefore = before.getCurrentStock();
        int logsBefore = eventLogMapper.listRecent(100).size();

        BorrowRecord record = borrowService.borrow(reader1Id, safeBookId);

        // 验证返回记录完整
        assertNotNull(record);
        assertEquals(reader1Id, record.getReaderId());
        assertEquals(safeBookId, record.getBookId());
        assertEquals(0, record.getStatus()); // status=0 在借中

        // 验证库存正确扣减
        Book after = bookMapper.findById(safeBookId);
        assertEquals(stockBefore - 1, after.getCurrentStock(),
                "库存应扣减1");

        // 验证 event_log 写入
        int logsAfter = eventLogMapper.listRecent(100).size();
        assertTrue(logsAfter > logsBefore, "应有新 event_log 写入");

        System.out.printf("  ✅ 借阅事务: 库存 %d→%d, 日志 %d→%d, record.id=%d%n",
                stockBefore, after.getCurrentStock(), logsBefore, logsAfter, record.getRecordId());
    }

    /**
     * R-02b: 异常场景——借阅不存在的书，不应产生脏数据
     */
    @Test
    void borrowNonExistentBookProducesNoDirtyData() {
        int stockBefore = bookMapper.findById(testBookId).getCurrentStock();

        BusinessException ex = assertThrows(BusinessException.class,
                () -> borrowService.borrow(reader1Id, 99999L));
        assertEquals("图书不存在", ex.getMessage());

        // 验证库存未变
        int stockAfter = bookMapper.findById(testBookId).getCurrentStock();
        assertEquals(stockBefore, stockAfter, "异常情况下库存不应变化");
    }
}
