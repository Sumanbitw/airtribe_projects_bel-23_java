package airtribe.projects.library_management_system.test;

import airtribe.projects.library_management_system.constants.LibraryConstants;
import airtribe.projects.library_management_system.entity.Book;
import airtribe.projects.library_management_system.entity.BookItem;
import airtribe.projects.library_management_system.entity.BookStatus;
import airtribe.projects.library_management_system.entity.LibraryBranch;
import airtribe.projects.library_management_system.entity.Loan;
import airtribe.projects.library_management_system.entity.Patron;
import airtribe.projects.library_management_system.entity.RecommendationType;
import airtribe.projects.library_management_system.entity.Reservation;
import airtribe.projects.library_management_system.entity.ReservationStatus;
import airtribe.projects.library_management_system.entity.SearchType;
import airtribe.projects.library_management_system.exception.BusinessRuleException;
import airtribe.projects.library_management_system.exception.InvalidDataException;
import airtribe.projects.library_management_system.exception.LibraryException;
import airtribe.projects.library_management_system.exception.NotFoundException;
import airtribe.projects.library_management_system.service.LibrarySystem;
import airtribe.projects.library_management_system.util.IdGenerator;

import java.time.Year;
import java.util.List;

/**
 * Manual test runner. Prints PASS or FAIL for each check.
 */
public class TestRunner {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        testBookManagementAndSearch();
        testPatronManagementAndHistory();
        testCheckoutReturnAndInventory();
        testBranchTransfer();
        testReservationAndNotification();
        testRecommendations();
        testValidationAndRules();

        System.out.println();
        System.out.println("Passed: " + passed + "  Failed: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testBookManagementAndSearch() {
        LibrarySystem library = freshLibrary();
        List<BookItem> copies = library.books().addBook(
                "Clean Code", "Robert C. Martin", "978-0132350884",
                Year.of(2008), "Software", LibraryConstants.DEFAULT_BRANCH_ID, 2
        );
        check(copies.size() == 2, "add book creates requested copies");
        check(library.books().listBooks().size() == 1, "same ISBN stays one catalog book");

        library.books().addBook(
                "Clean Code", "Robert C. Martin", "9780132350884",
                Year.of(2008), "Software", LibraryConstants.DEFAULT_BRANCH_ID, 1
        );
        check(library.books().listCopies().size() == 3, "adding existing ISBN adds copies");

        Book updated = library.books().updateBook(
                "9780132350884", "Clean Code, 2nd Notes", "Robert C. Martin",
                Year.of(2008), "Software"
        );
        check(updated.getTitle().equals("Clean Code, 2nd Notes"), "update book title");

        check(library.books().search(SearchType.TITLE, "clean").size() == 1, "search by title");
        check(library.books().search(SearchType.AUTHOR, "martin").size() == 1, "search by author");
        check(library.books().search(SearchType.ISBN, "978-0132350884").size() == 1, "search by ISBN");

        library.books().removeCopy(copies.get(0).getCopyId());
        check(library.books().listCopies().size() == 2, "remove a single available copy");
        library.books().removeBook("9780132350884");
        check(library.books().listBooks().isEmpty(), "remove book clears catalog and copies");
    }

    private static void testPatronManagementAndHistory() {
        LibrarySystem library = seededLibrary();
        Patron patron = library.patrons().registerPatron("Alice Shah", "alice@mail.com", "9000000001");
        library.patrons().updatePatron(patron.getId(), "Alice S.", "alice.shah@mail.com", "9000000009");
        check(library.patrons().getPatron(patron.getId()).getName().equals("Alice S."), "update patron");

        int copyId = firstCopyId(library, "9780132350884");
        library.lending().checkout(patron.getId(), copyId);
        library.lending().returnBook(copyId);
        check(library.patrons().getBorrowingHistory(patron.getId()).size() == 1, "borrowing history recorded");
    }

    private static void testCheckoutReturnAndInventory() {
        LibrarySystem library = seededLibrary();
        Patron patron = library.patrons().registerPatron("Alice Shah", "alice@mail.com", "9000000001");
        int copyId = firstCopyId(library, "9780132350884");

        check(library.inventory().getAvailableCopies().size() == 3, "seeded copies start available");
        Loan loan = library.lending().checkout(patron.getId(), copyId);
        check(loan.isActive(), "checkout creates active loan");
        check(library.books().getCopy(copyId).getStatus() == BookStatus.BORROWED, "copy marked borrowed");
        check(library.inventory().getBorrowedCopies().size() == 1, "inventory tracks borrowed copy");
        check(library.inventory().getAvailableCopies().size() == 2, "inventory tracks remaining available copies");

        library.lending().returnBook(copyId);
        check(library.books().getCopy(copyId).isAvailable(), "return makes copy available");
        check(library.inventory().getBorrowedCopies().isEmpty(), "borrowed inventory clears after return");
    }

    private static void testBranchTransfer() {
        LibrarySystem library = seededLibrary();
        LibraryBranch downtown = library.branches().addBranch("Downtown", "22 River Road");
        int copyId = firstCopyId(library, "9780441172719");
        library.branches().transferCopy(copyId, downtown.getBranchId());
        check(library.books().getCopy(copyId).getBranchId().equals(downtown.getBranchId()),
                "transfer moves copy to destination branch");
        check(library.branches().listTransfers().size() == 1, "transfer is recorded");
    }

    private static void testReservationAndNotification() {
        LibrarySystem library = seededLibrary();
        Patron alice = library.patrons().registerPatron("Alice Shah", "alice@mail.com", "9000000001");
        Patron bob = library.patrons().registerPatron("Bob Mehta", "bob@mail.com", "9000000002");
        int copyId = firstCopyId(library, "9780132350884");

        library.lending().checkout(alice.getId(), copyId);
        Reservation reservation = library.reservations().reserveBook(bob.getId(), "9780132350884");
        check(reservation.getStatus() == ReservationStatus.WAITING, "reservation starts waiting");

        library.lending().returnBook(copyId);
        Reservation ready = library.reservations().getReservation(reservation.getReservationId());
        check(ready.getStatus() == ReservationStatus.READY, "return makes reservation ready");
        check(library.books().getCopy(copyId).getStatus() == BookStatus.RESERVED, "returned copy held for reserver");
        check(!library.patrons().getPatron(bob.getId()).getNotifications().isEmpty(),
                "patron is notified when reserved book is available");

        try {
            library.lending().checkout(alice.getId(), copyId);
            fail("another patron should not checkout a reserved copy");
        } catch (BusinessRuleException e) {
            pass("reserved copy cannot be checked out by another patron");
        }

        library.lending().checkout(bob.getId(), copyId);
        check(library.reservations().getReservation(reservation.getReservationId()).getStatus()
                == ReservationStatus.FULFILLED, "checkout fulfills reservation");
    }

    private static void testRecommendations() {
        LibrarySystem library = seededLibrary();
        Patron alice = library.patrons().registerPatron("Alice Shah", "alice@mail.com", "9000000001");
        library.patrons().addPreferredGenre(alice.getId(), "Science Fiction");
        int copyId = firstCopyId(library, "9780132350884");
        library.lending().checkout(alice.getId(), copyId);
        library.lending().returnBook(copyId);

        List<Book> history = library.recommendations().recommend(alice.getId(), RecommendationType.HISTORY, 5);
        check(history.stream().anyMatch(book -> book.getIsbn().equals("9780201616224")),
                "history recommendations include same-genre software title");

        List<Book> preference = library.recommendations().recommend(alice.getId(), RecommendationType.PREFERENCE, 5);
        check(preference.stream().anyMatch(book -> book.getGenre().equals("Science Fiction")),
                "preference recommendations include preferred genre");

        List<Book> hybrid = library.recommendations().recommend(alice.getId(), RecommendationType.HYBRID, 5);
        check(!hybrid.isEmpty(), "hybrid recommendations are generated");
        check(hybrid.stream().noneMatch(book -> book.getIsbn().equals("9780132350884")),
                "recommendations exclude already borrowed titles");
    }

    private static void testValidationAndRules() {
        LibrarySystem library = freshLibrary();
        try {
            library.books().addBook(" ", "Author", "9780132350884", Year.of(2008),
                    "Software", LibraryConstants.DEFAULT_BRANCH_ID, 1);
            fail("blank title should be rejected");
        } catch (InvalidDataException e) {
            pass("blank title rejected");
        }
        try {
            library.patrons().getPatron("missing");
            fail("missing patron should fail");
        } catch (NotFoundException e) {
            pass("missing patron raises not found");
        }
        try {
            library.books().search(SearchType.TITLE, " ");
            fail("blank search should fail");
        } catch (LibraryException e) {
            pass("blank search rejected");
        }
    }

    private static LibrarySystem freshLibrary() {
        IdGenerator.reset();
        return new LibrarySystem();
    }

    private static LibrarySystem seededLibrary() {
        LibrarySystem library = freshLibrary();
        library.books().addBook("Clean Code", "Robert C. Martin", "9780132350884",
                Year.of(2008), "Software", LibraryConstants.DEFAULT_BRANCH_ID, 1);
        library.books().addBook("The Pragmatic Programmer", "Andrew Hunt", "9780201616224",
                Year.of(1999), "Software", LibraryConstants.DEFAULT_BRANCH_ID, 1);
        library.books().addBook("Dune", "Frank Herbert", "9780441172719",
                Year.of(1965), "Science Fiction", LibraryConstants.DEFAULT_BRANCH_ID, 1);
        return library;
    }

    private static int firstCopyId(LibrarySystem library, String isbn) {
        return library.books().listCopies().stream()
                .filter(copy -> copy.getBook().getIsbn().equals(isbn))
                .map(BookItem::getCopyId)
                .findFirst()
                .orElseThrow();
    }

    private static void check(boolean condition, String message) {
        if (condition) {
            pass(message);
        } else {
            fail(message);
        }
    }

    private static void pass(String message) {
        passed++;
        System.out.println("PASS: " + message);
    }

    private static void fail(String message) {
        failed++;
        System.out.println("FAIL: " + message);
    }
}
