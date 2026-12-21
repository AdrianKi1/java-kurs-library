package pl.kurs.library.repository;

import pl.kurs.library.domain.Loan;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryLoanRepository implements LoanRepository {

    private final ConcurrentHashMap<Long, Loan> loans = new ConcurrentHashMap<>();

    @Override
    public Loan save(Loan loan) {
        loans.put(loan.getId(), loan);
        return loan;
    }

    @Override
    public Optional<Loan> findById(Long id) {
        return Optional.ofNullable(loans.get(id));
    }

    @Override
    public List<Loan> findAll() {
        return List.copyOf(loans.values());
    }
}