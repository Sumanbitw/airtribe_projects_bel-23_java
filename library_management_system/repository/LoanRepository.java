package airtribe.projects.library_management_system.repository;

import airtribe.projects.library_management_system.entity.Loan;

import java.util.List;
import java.util.Optional;

public interface LoanRepository {

    void save(Loan loan);

    Optional<Loan> findById(String loanId);

    Optional<Loan> findActiveByCopyId(int copyId);

    List<Loan> findByPatronId(String patronId);

    List<Loan> findActiveLoans();

    List<Loan> findAll();
}
