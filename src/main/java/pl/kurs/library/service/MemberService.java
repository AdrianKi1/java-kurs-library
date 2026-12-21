package pl.kurs.library.service;

import pl.kurs.library.dto.MemberDto;
import pl.kurs.library.dto.LoanDto;
import java.util.List;

public interface MemberService {
    MemberDto register(MemberDto member);
    MemberDto findById(Long id);
    List<LoanDto> getActiveLoans(Long memberId);
}