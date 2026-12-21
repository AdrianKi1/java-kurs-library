package pl.kurs.library.dto;

public record CreateLoanRequest(Long memberId, Long bookId) {
}