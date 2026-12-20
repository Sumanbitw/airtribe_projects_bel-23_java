package airtribe.projects.library_management_system.service;

import airtribe.projects.library_management_system.constants.LibraryConstants;
import airtribe.projects.library_management_system.entity.BookItem;
import airtribe.projects.library_management_system.entity.BookStatus;
import airtribe.projects.library_management_system.entity.Loan;
import airtribe.projects.library_management_system.entity.Patron;
import airtribe.projects.library_management_system.exception.BusinessRuleException;
import airtribe.projects.library_management_system.exception.InvalidDataException;
import airtribe.projects.library_management_system.exception.NotFoundException;
import airtribe.projects.library_management_system.repository.BookItemRepository;
import airtribe.projects.library_management_system.repository.LoanRepository;
import airtribe.projects.library_management_system.repository.PatronRepository;
import airtribe.projects.library_management_system.util.IdGenerator;
import airtribe.projects.library_management_system.util.LibraryLogger;
import airtribe.projects.library_management_system.util.Validator;

import java.time.LocalDate;
import java.util.List;

public class LendingService {

    private final PatronRepository patronRepository;
    private final BookItemRepository bookItemRepository;
    private final LoanRepository loanRepository;
    private final ReservationService reservationService;

    public LendingService(PatronRepository patronRepository,
                          BookItemRepository bookItemRepository,
                          LoanRepository loanRepository,
                          ReservationService reservationService) {
        if (patronRepository == null || bookItemRepository == null
                || loanRepository == null || reservationService == null) {
            throw new InvalidDataException("Lending dependencies must not be null");
        }
        this.patronRepository = patronRepository;
        this.bookItemRepository = bookItemRepository;
        this.loanRepository = loanRepository;
        this.reservationService = reservationService;
    }

    public Loan checkoutByIsbn(String patronId, String isbn, String branchId) {
        String normalizedIsbn = Validator.normalizeIsbn(isbn);
        String cleanedBranchId = Validator.requireText(branchId, "Branch id");
        Patron patron = requirePatron(patronId);

        BookItem match = bookItemRepository.findByIsbn(normalizedIsbn).stream()
                .filter(copy -> copy.getBranchId().equals(cleanedBranchId))
                .filter(copy -> copy.isAvailable()
                        || (copy.getStatus() == BookStatus.RESERVED
                        && patron.getId().equals(copy.getReservedForPatronId())))
                .findFirst()
                .orElseThrow(() -> new BusinessRuleException(
                        "No checkout-ready copy of ISBN " + normalizedIsbn + " at branch " + cleanedBranchId
                ));
        return checkout(patron.getId(), match.getCopyId());
    }

    public Loan checkout(String patronId, int copyId) {
        Patron patron = requirePatron(patronId);
        BookItem copy = requireCopy(copyId);

        if (patron.getBorrowedCount() >= LibraryConstants.MAX_BOOKS_PER_PATRON) {
            throw new BusinessRuleException(
                    "Patron " + patron.getId() + " already has the maximum of "
                            + LibraryConstants.MAX_BOOKS_PER_PATRON + " books"
            );
        }
        if (copy.getStatus() == BookStatus.RESERVED
                && copy.getReservedForPatronId() != null
                && !copy.getReservedForPatronId().equals(patron.getId())) {
            throw new BusinessRuleException("Copy " + copyId + " is reserved for another patron");
        }
        if (!copy.isAvailable() && copy.getStatus() != BookStatus.RESERVED) {
            throw new BusinessRuleException("Copy " + copyId + " is not available for checkout");
        }

        LocalDate checkoutDate = LocalDate.now();
        LocalDate dueDate = checkoutDate.plusDays(LibraryConstants.LOAN_PERIOD_DAYS);
        copy.checkout(patron.getId(), dueDate);

        Loan loan = new Loan(
                IdGenerator.nextLoanId(),
                patron.getId(),
                copy.getCopyId(),
                copy.getBook().getIsbn(),
                copy.getBranchId(),
                checkoutDate,
                dueDate
        );
        patron.recordCheckout(loan.getLoanId(), copy.getCopyId());
        bookItemRepository.save(copy);
        patronRepository.save(patron);
        loanRepository.save(loan);
        reservationService.fulfillIfReady(patron.getId(), copy.getCopyId());
        LibraryLogger.info(
                "Checked out copy " + copyId + " to patron " + patron.getId()
                        + " as loan " + loan.getLoanId()
        );
        return loan;
    }

    public Loan returnBook(int copyId) {
        BookItem copy = requireCopy(copyId);
        Loan loan = loanRepository.findActiveByCopyId(copyId)
                .orElseThrow(() -> new BusinessRuleException("No active loan for copy " + copyId));
        Patron patron = requirePatron(loan.getPatronId());

        copy.markReturned();
        loan.markReturned(LocalDate.now());
        patron.recordReturn(copyId);
        bookItemRepository.save(copy);
        loanRepository.save(loan);
        patronRepository.save(patron);
        LibraryLogger.info("Returned copy " + copyId + " for loan " + loan.getLoanId());
        reservationService.onCopyReturned(copy);
        return loan;
    }

    public List<Loan> listActiveLoans() {
        return loanRepository.findActiveLoans();
    }

    private Patron requirePatron(String patronId) {
        String cleanedId = Validator.requireText(patronId, "Patron id");
        return patronRepository.findById(cleanedId)
                .orElseThrow(() -> new NotFoundException("Patron not found: " + cleanedId));
    }

    private BookItem requireCopy(int copyId) {
        return bookItemRepository.findById(copyId)
                .orElseThrow(() -> new NotFoundException("Book copy not found: " + copyId));
    }
}
