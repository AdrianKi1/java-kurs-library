package pl.kurs.library;

import pl.kurs.library.repository.*;
import pl.kurs.library.service.*;
import pl.kurs.library.controller.LibraryController;

public class Application {

    public static void main(String[] args) {

        BookRepository books = new InMemoryBookRepository();
        MemberRepository members = new InMemoryMemberRepository();
        LoanRepository loans = new InMemoryLoanRepository();

        BookService bookService = new BookServiceImpl(books);
        MemberService memberService = new MemberServiceImpl(members, loans);
        LoanService loanService = new LoanServiceImpl(books, members, loans);

        LibraryController controller = new LibraryController(bookService, memberService, loanService);

        System.out.println("Aplikacja biblioteki została uruchomiona!");
    }
}