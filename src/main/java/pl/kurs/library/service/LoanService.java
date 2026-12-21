package pl.kurs.library.service;

import pl.kurs.library.dto.LoanDto;
import java.util.List;

public interface LoanService {
    LoanDto borrow(Long memberId, Long bookId);
    LoanDto returnBook(Long loanId);
    List<LoanDto> findOverdue();
}