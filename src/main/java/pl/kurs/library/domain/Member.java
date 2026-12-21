package pl.kurs.library.domain;

import java.util.ArrayList;
import java.util.List;

public class Member {

    private Long id;
    private String name;
    private String email;
    private List<Loan> loans;

    public Member(Long id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.loans = new ArrayList<>();
    }

    public boolean canBorrow() {
        return loans.stream()
                .filter(loan -> loan.getReturnedAt() == null)
                .count() < 3;
    }

    public void addLoan(Loan loan) {
        loans.add(loan);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public List<Loan> getLoans() {
        return loans;
    }
}
