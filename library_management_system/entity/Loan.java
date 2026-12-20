package airtribe.projects.library_management_system.entity;

import airtribe.projects.library_management_system.exception.BusinessRuleException;
import airtribe.projects.library_management_system.util.Validator;

import java.time.LocalDate;
import java.util.Objects;

public class Loan {

    private final String loanId;
    private final String patronId;
    private final int copyId;
    private final String isbn;
    private final String branchId;
    private final LocalDate checkoutDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;
    private LoanStatus status;

    public Loan(String loanId,
                String patronId,
                int copyId,
                String isbn,
                String branchId,
                LocalDate checkoutDate,
                LocalDate dueDate) {
        this.loanId = Validator.requireText(loanId, "Loan id");
        this.patronId = Validator.requireText(patronId, "Patron id");
        this.copyId = copyId;
        this.isbn = Validator.requireText(isbn, "ISBN");
        this.branchId = Validator.requireText(branchId, "Branch id");
        this.checkoutDate = checkoutDate;
        this.dueDate = dueDate;
        this.status = LoanStatus.ACTIVE;
    }

    public String getLoanId() {
        return loanId;
    }

    public String getPatronId() {
        return patronId;
    }

    public int getCopyId() {
        return copyId;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getBranchId() {
        return branchId;
    }

    public LocalDate getCheckoutDate() {
        return checkoutDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public LoanStatus getStatus() {
        return status;
    }

    public boolean isActive() {
        return status == LoanStatus.ACTIVE;
    }

    public boolean isOverdue(LocalDate today) {
        return isActive() && today != null && today.isAfter(dueDate);
    }

    public void markReturned(LocalDate returnDate) {
        if (!isActive()) {
            throw new BusinessRuleException("Loan " + loanId + " is already returned");
        }
        if (returnDate == null) {
            throw new BusinessRuleException("Return date must not be null");
        }
        this.returnDate = returnDate;
        this.status = LoanStatus.RETURNED;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Loan loan)) {
            return false;
        }
        return loanId.equals(loan.loanId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(loanId);
    }

    @Override
    public String toString() {
        return loanId + " | patron=" + patronId + " | copy=" + copyId
                + " | isbn=" + isbn + " | " + status
                + " | due=" + dueDate;
    }
}
