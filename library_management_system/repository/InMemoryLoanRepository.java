package airtribe.projects.library_management_system.repository;

import airtribe.projects.library_management_system.entity.Loan;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryLoanRepository implements LoanRepository {

    private final Map<String, Loan> loans = new HashMap<>();

    @Override
    public void save(Loan loan) {
        loans.put(loan.getLoanId(), loan);
    }

    @Override
    public Optional<Loan> findById(String loanId) {
        return Optional.ofNullable(loans.get(loanId));
    }

    @Override
    public Optional<Loan> findActiveByCopyId(int copyId) {
        return loans.values().stream()
                .filter(loan -> loan.getCopyId() == copyId && loan.isActive())
                .findFirst();
    }

    @Override
    public List<Loan> findByPatronId(String patronId) {
        return loans.values().stream()
                .filter(loan -> loan.getPatronId().equals(patronId))
                .toList();
    }

    @Override
    public List<Loan> findActiveLoans() {
        return loans.values().stream()
                .filter(Loan::isActive)
                .toList();
    }

    @Override
    public List<Loan> findAll() {
        return List.copyOf(loans.values());
    }
}
