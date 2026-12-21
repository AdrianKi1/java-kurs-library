package pl.kurs.library.service;

import pl.kurs.library.domain.Member;
import pl.kurs.library.domain.Loan;
import pl.kurs.library.dto.MemberDto;
import pl.kurs.library.dto.LoanDto;
import pl.kurs.library.exception.MemberNotFoundException;
import pl.kurs.library.repository.MemberRepository;
import pl.kurs.library.repository.LoanRepository;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

public class MemberServiceImpl implements MemberService {

    private final MemberRepository memberRepository;
    private final LoanRepository loanRepository;
    private final AtomicLong idSequence = new AtomicLong(1);

    public MemberServiceImpl(MemberRepository memberRepository, LoanRepository loanRepository) {
        this.memberRepository = memberRepository;
        this.loanRepository = loanRepository;
    }

    @Override
    public MemberDto register(MemberDto memberDto) {
        Long id = memberDto.id() != null ? memberDto.id() : idSequence.getAndIncrement();

        Member member = new Member(id, memberDto.name(), memberDto.email());

        memberRepository.save(member);
        return toDto(member);
    }

    @Override
    public MemberDto findById(Long id) {
        Member member = memberRepository.findById(id).orElseThrow(() ->
                new MemberNotFoundException("Member not found"));

        return toDto(member);
    }

    @Override
    public List<LoanDto> getActiveLoans(Long memberId) {
        memberRepository.findById(memberId).orElseThrow(() -> new MemberNotFoundException("Member not found"));

        return loanRepository.findAll().stream()
                .filter(loan -> loan.getMember().getId().equals(memberId))
                .filter(loan -> loan.getReturnedAt() == null)
                .map(this::toLoanDto)
                .toList();
    }

    private MemberDto toDto(Member member) {
        return new MemberDto(member.getId(), member.getName(), member.getEmail());
    }

    private LoanDto toLoanDto(Loan loan) {
        return new LoanDto(loan.getId(), loan.getBook().getId(), loan.getMember().getId(), loan.getBorrowedAt(),
                loan.getDueDate(), loan.getReturnedAt());
    }
}