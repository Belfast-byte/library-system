package com.example.library.event;

public class BorrowSucceededEvent {
    private final Long readerId;
    private final Long bookId;
    private final Long recordId;
    private final Integer remainingStock;

    public BorrowSucceededEvent(Long readerId, Long bookId, Long recordId, Integer remainingStock) {
        this.readerId = readerId;
        this.bookId = bookId;
        this.recordId = recordId;
        this.remainingStock = remainingStock;
    }

    public Long getReaderId() { return readerId; }
    public Long getBookId() { return bookId; }
    public Long getRecordId() { return recordId; }
    public Integer getRemainingStock() { return remainingStock; }
}
