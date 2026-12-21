package pl.kurs.library.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Loan {

    private Long id;
    private Book book;
    private Member member;
    private LocalDateTime borrowedAt;
    private LocalDate dueDate;
    private LocalDateTime returnedAt;

    public Loan(Long id, Book book, Member member, LocalDateTime borrowedAt, LocalDate dueDate) {
        this.id = id;
        this.book = book;
        this.member = member;
        this.borrowedAt = borrowedAt;
        this.dueDate = dueDate;
        this.returnedAt = null;
    }

    public boolean isOverdue() {
        return returnedAt == null && dueDate.isBefore(LocalDate.now());
    }

    public void markReturned() {
        if (returnedAt != null) {
            throw new IllegalStateException("Loan has already been returned");
        }

        returnedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Book getBook() {
        return book;
    }

    public Member getMember() {
        return member;
    }

    public LocalDateTime getBorrowedAt() {
        return borrowedAt;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDateTime getReturnedAt() {
        return returnedAt;
    }
}
