package pl.kurs.library;

import org.junit.jupiter.api.Test;
import pl.kurs.library.domain.Book;
import pl.kurs.library.domain.Member;
import pl.kurs.library.domain.Loan;
import pl.kurs.library.dto.LoanDto;
import pl.kurs.library.exception.BookNotAvailableException;
import pl.kurs.library.dto.BookDto;
import pl.kurs.library.domain.*;
import pl.kurs.library.repository.*;
import pl.kurs.library.service.*;
import pl.kurs.library.exception.LoanLimitExceededException;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class LibraryTest {

    @Test
    void bookShouldDecreaseAvailableCopiesWhenBorrowed() {
        Book book = new Book(1L, "123", "Java", "Jan Kowalski", 2024, 2);
        book.borrow();
        assertEquals(1, book.getAvailableCopies());
    }

    @Test
    void bookShouldThrowExceptionWhenNoCopiesAreAvailable() {
        Book book = new Book(1L, "123", "Java", "Jan Kowalski", 2024, 0);
        assertThrows(BookNotAvailableException.class, book::borrow);
    }

    @Test
    void memberShouldNotBorrowMoreThanThreeActiveLoans() {
        Member member = new Member(1L, "Adam", "adam@example.com");

        for (long i = 1; i <= 3; i++) {
            Book book = new Book(i, "ISBN-" + i, "Book " + i, "Author", 2024, 1);
            member.addLoan(new Loan(i, book, member, LocalDateTime.now(), LocalDate.now().plusDays(30)));
        }

        assertFalse(member.canBorrow());
    }

    @Test
    void loanShouldBeMarkedAsReturned() {
        Member member = new Member(1L, "Adam", "adam@example.com");
        Book book = new Book(1L, "123", "Java", "Author", 2024, 1);

        Loan loan = new Loan(1L, book, member, LocalDateTime.now(), LocalDate.now().plusDays(30));
        loan.markReturned();
        assertNotNull(loan.getReturnedAt());
    }

    @Test
    void returnedLoanShouldNotBeMarkedReturnedAgain() {
        Member member = new Member(1L, "Adam", "adam@example.com");
        Book book = new Book(1L, "123", "Java", "Author", 2024, 1);

        Loan loan = new Loan(1L, book, member, LocalDateTime.now(), LocalDate.now().plusDays(30));
        loan.markReturned();
        assertThrows(IllegalStateException.class, loan::markReturned);


    }

    @Test
    void bookShouldIncreaseAvailableCopiesWhenReturned() {
        Book book = new Book(1L, "123", "Java", "Author", 2024, 1);

        book.returnBack();
        assertEquals(2, book.getAvailableCopies());
    }

    @Test
    void loanShouldBeOverdueWhenDueDateHasPassed() {
        Member member = new Member(1L, "Adam", "adam@example.com");
        Book book = new Book(1L, "123", "Java", "Author", 2024, 1);

        Loan loan = new Loan(1L, book, member, LocalDateTime.now(), LocalDate.now().minusDays(1));
        assertTrue(loan.isOverdue());
    }

    @Test
    void returnedLoanShouldNotBeOverdue() {
        Member member = new Member(1L, "Adam", "adam@example.com");
        Book book = new Book(1L, "123", "Java", "Author", 2024, 1);

        Loan loan = new Loan(1L, book, member, LocalDateTime.now(), LocalDate.now().minusDays(1));
        loan.markReturned();
        assertFalse(loan.isOverdue());
    }

    @Test
    void bookServiceShouldSearchByTitleAndAuthor() {
        BookRepository repository = new InMemoryBookRepository();
        BookService service = new BookServiceImpl(repository);

        service.addBook(new BookDto(null, "111", "Java Basics", "Adam Nowak", 2024, 2));

        assertEquals(1, service.search("java").size());
        assertEquals(1, service.search("nowak").size());
    }

    @Test
    void loanServiceShouldBorrowAndReturnBook() {
        BookRepository books = new InMemoryBookRepository();
        MemberRepository members = new InMemoryMemberRepository();
        LoanRepository loans = new InMemoryLoanRepository();

        books.save(new Book(1L, "111", "Java", "Author", 2024, 2));
        members.save(new Member(1L, "Adam", "adam@example.com"));

        LoanService service = new LoanServiceImpl(books, members, loans);

        LoanDto borrowed = service.borrow(1L, 1L);

        assertEquals(1, books.findById(1L).orElseThrow().getAvailableCopies());
        assertNull(borrowed.returnedAt());

        LoanDto returned = service.returnBook(borrowed.id());

        assertNotNull(returned.returnedAt());
        assertEquals(2, books.findById(1L).orElseThrow().getAvailableCopies());
    }

    @Test
    void loanServiceShouldRejectFourthActiveLoan() {
        BookRepository books = new InMemoryBookRepository();
        MemberRepository members = new InMemoryMemberRepository();
        LoanRepository loans = new InMemoryLoanRepository();

        members.save(new Member(1L, "Adam", "adam@example.com"));

        for (long i = 1; i <= 4; i++) {
            books.save(new Book(i, "ISBN-" + i, "Book " + i, "Author", 2024, 1));
        }

        LoanService service = new LoanServiceImpl(books, members, loans);

        service.borrow(1L, 1L);
        service.borrow(1L, 2L);
        service.borrow(1L, 3L);

        assertThrows(LoanLimitExceededException.class, () -> service.borrow(1L, 4L));
    }
}