package pl.kurs.library.controller;

import pl.kurs.library.dto.BookDto;
import pl.kurs.library.dto.MemberDto;
import pl.kurs.library.dto.LoanDto;
import pl.kurs.library.service.BookService;
import pl.kurs.library.service.MemberService;
import pl.kurs.library.service.LoanService;

import java.util.List;

public class LibraryController {

    private final BookService bookService;
    private final MemberService memberService;
    private final LoanService loanService;

    public LibraryController(BookService bookService, MemberService memberService, LoanService loanService) {
        this.bookService = bookService;
        this.memberService = memberService;
        this.loanService = loanService;
    }

    public BookDto handleAddBook(BookDto book) {
        return bookService.addBook(book);
    }

    public BookDto handleFindBook(String isbn) {
        return bookService.findByIsbn(isbn);
    }

    public List<BookDto> handleFindAvailableBooks() {
        return bookService.findAvailable();
    }

    public List<BookDto> handleSearchBooks(String query) {
        return bookService.search(query);
    }

    public MemberDto handleRegisterMember(MemberDto member) {
        return memberService.register(member);
    }

    public MemberDto handleFindMember(Long id) {
        return memberService.findById(id);
    }

    public List<LoanDto> handleGetActiveLoans(Long memberId) {
        return memberService.getActiveLoans(memberId);
    }

    public LoanDto handleBorrowBook(Long memberId, Long bookId) {
        return loanService.borrow(memberId, bookId);
    }

    public LoanDto handleReturnBook(Long loanId) {
        return loanService.returnBook(loanId);
    }

    public List<LoanDto> handleFindOverdueLoans() {
        return loanService.findOverdue();
    }
}