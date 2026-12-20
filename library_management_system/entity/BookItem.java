package airtribe.projects.library_management_system.entity;

import airtribe.projects.library_management_system.exception.BusinessRuleException;
import airtribe.projects.library_management_system.exception.InvalidDataException;
import airtribe.projects.library_management_system.util.Validator;

import java.time.LocalDate;
import java.util.Objects;

/**
 * One physical copy of a catalog {@link Book}, located at a branch.
 */
public class BookItem {

    private final int copyId;
    private final Book book;
    private String branchId;
    private BookStatus status;
    private String borrowedByPatronId;
    private String reservedForPatronId;
    private LocalDate dueDate;

    public BookItem(int copyId, Book book, String branchId) {
        if (copyId <= 0) {
            throw new InvalidDataException("Copy id must be greater than zero");
        }
        if (book == null) {
            throw new InvalidDataException("Book must not be null");
        }
        this.copyId = copyId;
        this.book = book;
        this.branchId = Validator.requireText(branchId, "Branch id");
        this.status = BookStatus.AVAILABLE;
    }

    public int getCopyId() {
        return copyId;
    }

    public Book getBook() {
        return book;
    }

    public String getBranchId() {
        return branchId;
    }

    public BookStatus getStatus() {
        return status;
    }

    public String getBorrowedByPatronId() {
        return borrowedByPatronId;
    }

    public String getReservedForPatronId() {
        return reservedForPatronId;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public boolean isAvailable() {
        return status == BookStatus.AVAILABLE;
    }

    public boolean isBorrowed() {
        return status == BookStatus.BORROWED;
    }

    public void checkout(String patronId, LocalDate dueDate) {
        String cleanedPatronId = Validator.requireText(patronId, "Patron id");
        if (dueDate == null) {
            throw new InvalidDataException("Due date must not be null");
        }
        if (status == BookStatus.BORROWED) {
            throw new BusinessRuleException("Copy " + copyId + " is already borrowed");
        }
        if (status == BookStatus.IN_TRANSIT) {
            throw new BusinessRuleException("Copy " + copyId + " is in transit");
        }
        if (status == BookStatus.RESERVED
                && reservedForPatronId != null
                && !reservedForPatronId.equals(cleanedPatronId)) {
            throw new BusinessRuleException(
                    "Copy " + copyId + " is reserved for patron " + reservedForPatronId
            );
        }
        this.status = BookStatus.BORROWED;
        this.borrowedByPatronId = cleanedPatronId;
        this.reservedForPatronId = null;
        this.dueDate = dueDate;
    }

    public void markReturned() {
        if (status != BookStatus.BORROWED) {
            throw new BusinessRuleException("Copy " + copyId + " is not currently borrowed");
        }
        this.status = BookStatus.AVAILABLE;
        this.borrowedByPatronId = null;
        this.dueDate = null;
    }

    public void holdForReservation(String patronId) {
        if (status != BookStatus.AVAILABLE) {
            throw new BusinessRuleException("Only an available copy can be held for a reservation");
        }
        this.status = BookStatus.RESERVED;
        this.reservedForPatronId = Validator.requireText(patronId, "Patron id");
    }

    public void releaseReservationHold() {
        if (status != BookStatus.RESERVED) {
            throw new BusinessRuleException("Copy " + copyId + " is not on reservation hold");
        }
        this.status = BookStatus.AVAILABLE;
        this.reservedForPatronId = null;
    }

    public void markInTransit() {
        if (status != BookStatus.AVAILABLE) {
            throw new BusinessRuleException("Only an available copy can be transferred");
        }
        this.status = BookStatus.IN_TRANSIT;
    }

    public void completeTransfer(String destinationBranchId) {
        if (status != BookStatus.IN_TRANSIT) {
            throw new BusinessRuleException("Copy " + copyId + " is not in transit");
        }
        this.branchId = Validator.requireText(destinationBranchId, "Destination branch id");
        this.status = BookStatus.AVAILABLE;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof BookItem bookItem)) {
            return false;
        }
        return copyId == bookItem.copyId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(copyId);
    }

    @Override
    public String toString() {
        return "Copy " + copyId + " of " + book.getTitle()
                + " at " + branchId + " [" + status + "]";
    }
}
