package airtribe.projects.library_management_system.service;

import airtribe.projects.library_management_system.constants.LibraryConstants;
import airtribe.projects.library_management_system.notification.LibraryEventPublisher;
import airtribe.projects.library_management_system.notification.LoggingObserver;
import airtribe.projects.library_management_system.notification.PatronNotificationObserver;
import airtribe.projects.library_management_system.repository.BookItemRepository;
import airtribe.projects.library_management_system.repository.BookRepository;
import airtribe.projects.library_management_system.repository.BranchRepository;
import airtribe.projects.library_management_system.repository.InMemoryBookItemRepository;
import airtribe.projects.library_management_system.repository.InMemoryBookRepository;
import airtribe.projects.library_management_system.repository.InMemoryBranchRepository;
import airtribe.projects.library_management_system.repository.InMemoryLoanRepository;
import airtribe.projects.library_management_system.repository.InMemoryPatronRepository;
import airtribe.projects.library_management_system.repository.InMemoryReservationRepository;
import airtribe.projects.library_management_system.repository.InMemoryTransferRepository;
import airtribe.projects.library_management_system.repository.LoanRepository;
import airtribe.projects.library_management_system.repository.PatronRepository;
import airtribe.projects.library_management_system.repository.ReservationRepository;
import airtribe.projects.library_management_system.repository.TransferRepository;

/**
 * Composition root that wires repositories, services, and observers.
 */
public class LibrarySystem {

    private final BookService bookService;
    private final PatronService patronService;
    private final LendingService lendingService;
    private final InventoryService inventoryService;
    private final BranchService branchService;
    private final ReservationService reservationService;
    private final RecommendationService recommendationService;

    public LibrarySystem() {
        BookRepository bookRepository = new InMemoryBookRepository();
        BookItemRepository bookItemRepository = new InMemoryBookItemRepository();
        PatronRepository patronRepository = new InMemoryPatronRepository();
        BranchRepository branchRepository = new InMemoryBranchRepository();
        LoanRepository loanRepository = new InMemoryLoanRepository();
        ReservationRepository reservationRepository = new InMemoryReservationRepository();
        TransferRepository transferRepository = new InMemoryTransferRepository();

        LibraryEventPublisher eventPublisher = new LibraryEventPublisher();
        eventPublisher.subscribe(new PatronNotificationObserver());
        eventPublisher.subscribe(new LoggingObserver());

        this.bookService = new BookService(bookRepository, bookItemRepository, branchRepository);
        this.patronService = new PatronService(patronRepository, loanRepository);
        this.inventoryService = new InventoryService(bookItemRepository);
        this.branchService = new BranchService(branchRepository, bookItemRepository, transferRepository);
        this.reservationService = new ReservationService(
                reservationRepository,
                patronRepository,
                bookRepository,
                bookItemRepository,
                eventPublisher
        );
        this.lendingService = new LendingService(
                patronRepository,
                bookItemRepository,
                loanRepository,
                reservationService
        );
        this.recommendationService = new RecommendationService(
                patronRepository,
                bookRepository,
                loanRepository
        );

        this.branchService.addBranch(
                LibraryConstants.DEFAULT_BRANCH_ID,
                LibraryConstants.DEFAULT_BRANCH_NAME,
                "1 Library Street"
        );
    }

    public BookService books() {
        return bookService;
    }

    public PatronService patrons() {
        return patronService;
    }

    public LendingService lending() {
        return lendingService;
    }

    public InventoryService inventory() {
        return inventoryService;
    }

    public BranchService branches() {
        return branchService;
    }

    public ReservationService reservations() {
        return reservationService;
    }

    public RecommendationService recommendations() {
        return recommendationService;
    }
}
