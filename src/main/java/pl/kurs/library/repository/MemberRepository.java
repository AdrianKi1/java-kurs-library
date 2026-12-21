package pl.kurs.library.repository;

import pl.kurs.library.domain.Member;
import java.util.Optional;

public interface MemberRepository {
    Member save(Member member);
    Optional<Member> findById(Long id);
}