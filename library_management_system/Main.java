package airtribe.projects.library_management_system;

import airtribe.projects.library_management_system.constants.LibraryConstants;
import airtribe.projects.library_management_system.entity.Book;
import airtribe.projects.library_management_system.entity.BookItem;
import airtribe.projects.library_management_system.entity.BookStatus;
import airtribe.projects.library_management_system.entity.LibraryBranch;
import airtribe.projects.library_management_system.entity.Loan;
import airtribe.projects.library_management_system.entity.Patron;
import airtribe.projects.library_management_system.entity.RecommendationType;
import airtribe.projects.library_management_system.entity.Reservation;
import airtribe.projects.library_management_system.entity.SearchType;
import airtribe.projects.library_management_system.exception.LibraryException;
import airtribe.projects.library_management_system.service.LibrarySystem;

import java.time.Year;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Console UI for the Library Management System.
 * Pass {@code --demo} to run a non-interactive walkthrough.
 */
public class Main {

    private final Scanner scanner;
    private final LibrarySystem library;

    public Main() {
        this.scanner = new Scanner(System.in);
        this.library = new LibrarySystem();
    }

    public static void main(String[] args) {
        Main app = new Main();
        if (args.length > 0 && "--demo".equals(args[0])) {
            app.runDemo();
            return;
        }
        app.run();
    }

    private void run() {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = readLine("Enter option: ");
            try {
                switch (choice) {
                    case "1" -> addBook();
                    case "2" -> updateBook();
                    case "3" -> removeBook();
                    case "4" -> searchBooks();
                    case "5" -> showInventory();
                    case "6" -> registerPatron();
                    case "7" -> updatePatron();
                    case "8" -> showPatronHistory();
                    case "9" -> checkoutBook();
                    case "10" -> returnBook();
                    case "11" -> addBranch();
                    case "12" -> transferCopy();
                    case "13" -> reserveBook();
                    case "14" -> cancelReservation();
                    case "15" -> recommendBooks();
                    case "16" -> showNotifications();
                    case "17" -> runDemo();
                    case "0" -> {
                        running = false;
                        System.out.println("Goodbye.");
                    }
                    default -> System.out.println("Unknown option.");
                }
            } catch (LibraryException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("===== Library Management System =====");
        System.out.println("1.  Add book");
        System.out.println("2.  Update book");
        System.out.println("3.  Remove book");
        System.out.println("4.  Search books");
        System.out.println("5.  Inventory summary");
        System.out.println("6.  Register patron");
        System.out.println("7.  Update patron");
        System.out.println("8.  Patron borrowing history");
        System.out.println("9.  Checkout book");
        System.out.println("10. Return book");
        System.out.println("11. Add branch");
        System.out.println("12. Transfer copy");
        System.out.println("13. Reserve book");
        System.out.println("14. Cancel reservation");
        System.out.println("15. Recommend books");
        System.out.println("16. Patron notifications");
        System.out.println("17. Run demo");
        System.out.println("0.  Exit");
    }

    private void addBook() {
        String title = readLine("Title: ");
        String author = readLine("Author: ");
        String isbn = readLine("ISBN: ");
        Year year = Year.of(readInt("Publication year: "));
        String genre = readLine("Genre: ");
        String branchId = readLine("Branch id [" + LibraryConstants.DEFAULT_BRANCH_ID + "]: ");
        if (branchId.isBlank()) {
            branchId = LibraryConstants.DEFAULT_BRANCH_ID;
        }
        int quantity = readInt("Quantity: ");
        List<BookItem> copies = library.books().addBook(
                title, author, isbn, year, genre, branchId, quantity
        );
        System.out.println("Added " + copies.size() + " copy(ies). Copy ids: "
                + copies.stream().map(BookItem::getCopyId).toList());
    }

    private void updateBook() {
        String isbn = readLine("ISBN: ");
        String title = readLine("Title: ");
        String author = readLine("Author: ");
        Year year = Year.of(readInt("Publication year: "));
        String genre = readLine("Genre: ");
        Book book = library.books().updateBook(isbn, title, author, year, genre);
        System.out.println("Updated " + book);
    }

    private void removeBook() {
        String isbn = readLine("ISBN: ");
        library.books().removeBook(isbn);
        System.out.println("Book removed.");
    }

    private void searchBooks() {
        System.out.println("Search by: 1) Title  2) Author  3) ISBN");
        String mode = readLine("Choice: ");
        SearchType type = switch (mode) {
            case "1" -> SearchType.TITLE;
            case "2" -> SearchType.AUTHOR;
            case "3" -> SearchType.ISBN;
            default -> throw new LibraryException("Unknown search option");
        };
        List<Book> matches = library.books().search(type, readLine("Query: "));
        printBooks(matches);
    }

    private void showInventory() {
        Map<BookStatus, Integer> summary = library.inventory().summarize();
        System.out.println("Inventory:");
        summary.forEach((status, count) -> System.out.println("  " + status + ": " + count));
        System.out.println("Available copies:");
        printCopies(library.inventory().getAvailableCopies());
        System.out.println("Borrowed copies:");
        printCopies(library.inventory().getBorrowedCopies());
    }

    private void registerPatron() {
        Patron patron = library.patrons().registerPatron(
                readLine("Name: "),
                readLine("Email: "),
                readLine("Phone: ")
        );
        System.out.println("Registered " + patron);
    }

    private void updatePatron() {
        Patron patron = library.patrons().updatePatron(
                readLine("Patron id: "),
                readLine("Name: "),
                readLine("Email: "),
                readLine("Phone: ")
        );
        System.out.println("Updated " + patron);
    }

    private void showPatronHistory() {
        String patronId = readLine("Patron id: ");
        List<Loan> history = library.patrons().getBorrowingHistory(patronId);
        if (history.isEmpty()) {
            System.out.println("No borrowing history.");
            return;
        }
        history.forEach(System.out::println);
    }

    private void checkoutBook() {
        String patronId = readLine("Patron id: ");
        int copyId = readInt("Copy id: ");
        Loan loan = library.lending().checkout(patronId, copyId);
        System.out.println("Checked out: " + loan);
    }

    private void returnBook() {
        int copyId = readInt("Copy id: ");
        Loan loan = library.lending().returnBook(copyId);
        System.out.println("Returned: " + loan);
    }

    private void addBranch() {
        LibraryBranch branch = library.branches().addBranch(
                readLine("Branch name: "),
                readLine("Address: ")
        );
        System.out.println("Created " + branch);
    }

    private void transferCopy() {
        int copyId = readInt("Copy id: ");
        String destination = readLine("Destination branch id: ");
        System.out.println(library.branches().transferCopy(copyId, destination));
    }

    private void reserveBook() {
        Reservation reservation = library.reservations().reserveBook(
                readLine("Patron id: "),
                readLine("ISBN: ")
        );
        System.out.println("Reserved: " + reservation);
    }

    private void cancelReservation() {
        library.reservations().cancelReservation(readLine("Reservation id: "));
        System.out.println("Reservation cancelled.");
    }

    private void recommendBooks() {
        String patronId = readLine("Patron id: ");
        System.out.println("Strategy: 1) History  2) Preference  3) Hybrid");
        String mode = readLine("Choice: ");
        RecommendationType type = switch (mode) {
            case "1" -> RecommendationType.HISTORY;
            case "2" -> RecommendationType.PREFERENCE;
            case "3" -> RecommendationType.HYBRID;
            default -> throw new LibraryException("Unknown recommendation option");
        };
        printBooks(library.recommendations().recommend(patronId, type, 5));
    }

    private void showNotifications() {
        Patron patron = library.patrons().getPatron(readLine("Patron id: "));
        if (patron.getNotifications().isEmpty()) {
            System.out.println("No notifications.");
            return;
        }
        patron.getNotifications().forEach(System.out::println);
    }

    private void runDemo() {
        System.out.println();
        System.out.println("===== Demo walkthrough =====");
        LibraryBranch downtown = library.branches().addBranch("Downtown", "22 River Road");

        library.books().addBook("Clean Code", "Robert C. Martin", "9780132350884",
                Year.of(2008), "Software", LibraryConstants.DEFAULT_BRANCH_ID, 1);
        library.books().addBook("The Pragmatic Programmer", "Andrew Hunt", "9780201616224",
                Year.of(1999), "Software", LibraryConstants.DEFAULT_BRANCH_ID, 1);
        library.books().addBook("Dune", "Frank Herbert", "9780441172719",
                Year.of(1965), "Science Fiction", downtown.getBranchId(), 1);
        library.books().addBook("Neuromancer", "William Gibson", "9780441569595",
                Year.of(1984), "Science Fiction", LibraryConstants.DEFAULT_BRANCH_ID, 1);

        Patron alice = library.patrons().registerPatron("Alice Shah", "alice@mail.com", "9000000001");
        Patron bob = library.patrons().registerPatron("Bob Mehta", "bob@mail.com", "9000000002");
        library.patrons().addPreferredGenre(alice.getId(), "Science Fiction");

        List<BookItem> cleanCodeCopies = library.books().listCopies().stream()
                .filter(copy -> copy.getBook().getIsbn().equals("9780132350884"))
                .toList();
        int cleanCodeCopyId = cleanCodeCopies.get(0).getCopyId();

        library.lending().checkout(alice.getId(), cleanCodeCopyId);
        library.reservations().reserveBook(bob.getId(), "9780132350884");
        library.lending().returnBook(cleanCodeCopyId);

        System.out.println("Search by author Martin:");
        printBooks(library.books().search(SearchType.AUTHOR, "Martin"));
        System.out.println("Bob notifications:");
        library.patrons().getPatron(bob.getId()).getNotifications().forEach(System.out::println);
        System.out.println("Alice recommendations:");
        printBooks(library.recommendations().recommend(alice.getId(), RecommendationType.HYBRID, 3));
        System.out.println("Inventory after demo:");
        library.inventory().summarize()
                .forEach((status, count) -> System.out.println("  " + status + ": " + count));
        System.out.println("Demo complete.");
    }

    private void printBooks(List<Book> books) {
        if (books.isEmpty()) {
            System.out.println("No books matched.");
            return;
        }
        books.forEach(book -> System.out.println("  " + book));
    }

    private void printCopies(List<BookItem> copies) {
        if (copies.isEmpty()) {
            System.out.println("  none");
            return;
        }
        copies.forEach(copy -> System.out.println("  " + copy));
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    private int readInt(String prompt) {
        String raw = readLine(prompt);
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            throw new LibraryException("Expected a whole number");
        }
    }
}
