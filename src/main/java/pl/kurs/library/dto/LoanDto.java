package pl.kurs.library.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record LoanDto(Long id, Long bookId, Long memberId, LocalDateTime borrowedAt, LocalDate dueDate,
                      LocalDateTime returnedAt) {
}