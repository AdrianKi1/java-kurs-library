package pl.kurs.library.service;

import pl.kurs.library.domain.Book;
import pl.kurs.library.domain.Member;
import pl.kurs.library.domain.Loan;
import pl.kurs.library.dto.LoanDto;
import pl.kurs.library.exception.BookNotFoundException;
import pl.kurs.library.exception.MemberNotFoundException;
import pl.kurs.library.exception.LoanNotFoundException;
import pl.kurs.library.exception.LoanLimitExceededException;
import pl.kurs.library.repository.BookRepository;
import pl.kurs.library.repository.MemberRepository;
import pl.kurs.library.repository.LoanRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

public class LoanServiceImpl implements LoanService {

    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final LoanRepository loanRepository;
    private final AtomicLong idSequence = new AtomicLong(1);

    public LoanServiceImpl(BookRepository bookRepository, MemberRepository memberRepository,
                           LoanRepository loanRepository) {
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
        this.loanRepository = loanRepository;
    }

    @Override
    public LoanDto borrow(Long memberId, Long bookId) {
        Member member = memberRepository.findById(memberId).orElseThrow(() ->
                new MemberNotFoundException("Member not found"));

        Book book = bookRepository.findById(bookId).orElseThrow(() -> new BookNotFoundException("Book not found"));

        if (!member.canBorrow()) {
            throw new LoanLimitExceededException("Member has reached the loan limit");
        }

        book.borrow();

        LocalDateTime borrowedAt = LocalDateTime.now();
        LocalDate dueDate = LocalDate.now().plusDays(30);

        Loan loan = new Loan(idSequence.getAndIncrement(), book, member, borrowedAt, dueDate);

        member.addLoan(loan);
        bookRepository.save(book);
        memberRepository.save(member);
        loanRepository.save(loan);

        return toDto(loan);
    }

    @Override
    public LoanDto returnBook(Long loanId) {
        Loan loan = loanRepository.findById(loanId).orElseThrow(() -> new LoanNotFoundException("Loan not found"));
        loan.markReturned();
        loan.getBook().returnBack();

        bookRepository.save(loan.getBook());
        loanRepository.save(loan);

        return toDto(loan);
    }

    @Override
    public List<LoanDto> findOverdue() {
        return loanRepository.findAll().stream()
                .filter(Loan::isOverdue)
                .map(this::toDto)
                .toList();
    }

    private LoanDto toDto(Loan loan) {
        return new LoanDto(loan.getId(), loan.getBook().getId(), loan.getMember().getId(), loan.getBorrowedAt(),
                loan.getDueDate(), loan.getReturnedAt());
    }
}