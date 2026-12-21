package pl.kurs.library.repository;

import pl.kurs.library.domain.Member;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryMemberRepository implements MemberRepository {

    private final ConcurrentHashMap<Long, Member> members = new ConcurrentHashMap<>();

    @Override
    public Member save(Member member) {
        members.put(member.getId(), member);
        return member;
    }

    @Override
    public Optional<Member> findById(Long id) {
        return Optional.ofNullable(members.get(id));
    }
}