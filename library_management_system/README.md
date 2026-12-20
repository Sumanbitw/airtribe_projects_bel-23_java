# Library Management System

Console-based library system in Core Java. Librarians can manage catalog books, physical copies, patrons, lending, inventory, branches, reservations, and recommendations. All data is stored in memory.

Package: `airtribe.projects.library_management_system`

Java 17 or newer.

## Features

### Core
- Add, update, remove, and search books by title, author, or ISBN
- Register and update patrons
- Track patron borrowing history
- Checkout and return books
- Track available, borrowed, reserved, and in-transit copies

### Extensions
- Multiple branches and copy transfers
- Reservations with a waiting queue
- Notifications when a reserved book becomes available
- Recommendations from borrowing history, preferences, or a hybrid of both

## Compile and run

From this folder:

```bash
sh run.sh
sh run.sh --demo
sh run.sh test
```

From the `Basics` project root:

```bash
javac -d out $(find src/airtribe/projects/library_management_system -name "*.java")
java -cp out airtribe.projects.library_management_system.Main
java -cp out airtribe.projects.library_management_system.Main --demo
java -cp out airtribe.projects.library_management_system.test.TestRunner
```

In IntelliJ IDEA, run `Main.java` under `airtribe.projects.library_management_system`.

A default branch `BR-MAIN` is created at startup.

## Project structure

```text
library_management_system/
├── Main.java
├── entity/            Book, BookItem, Patron, Loan, Reservation, LibraryBranch
├── repository/        interfaces + in-memory Map implementations
├── service/           book, patron, lending, inventory, branch, reservation, recommendation
├── search/            Strategy implementations for catalog search
├── recommendation/    Strategy implementations for recommendations
├── notification/      Observer publisher and listeners
├── factory/           LibraryFactory
├── exception/         domain exceptions
├── util/              validation, IDs, logging
├── constants/
├── test/TestRunner.java
└── README.md
```

## Design

### OOP
- **Encapsulation:** entity fields are private; status changes go through methods such as `BookItem.checkout()`.
- **Abstraction:** services depend on repository and strategy interfaces.
- **Inheritance:** `Patron` extends `Person` and supplies `getRole()`.
- **Polymorphism:** search, recommendation, and notification behavior is selected through interfaces.

### SOLID
- **SRP:** each service owns one use case; repositories only store data.
- **OCP:** a new search or recommendation algorithm is a new strategy class.
- **LSP:** every `BookSearchStrategy`, `RecommendationStrategy`, and `BookAvailableObserver` can replace another.
- **ISP:** search, recommendation, and notification each have a small interface.
- **DIP:** services receive repository interfaces from `LibrarySystem`.

### Design patterns
| Pattern | Where |
| --- | --- |
| Strategy | `BookSearchStrategy`, `RecommendationStrategy` |
| Observer | `LibraryEventPublisher` notifies patrons when a reserved copy is ready |
| Factory | `LibraryFactory` creates books, copies, patrons, branches, and strategies |
| Repository | in-memory stores behind interfaces |

### Collections
- `Map` for ISBN, copy id, patron id, branch id, loan id, and reservation id lookup
- `List` for search results, borrowing history, and notifications
- `Set` for a patron's current copies and preferences
- Queue-like reservation order using creation time on open reservations

### Logging
`LibraryLogger` uses `java.util.logging` for catalog changes, patron updates, checkout/return, transfers, reservations, and errors.

## Lending rules
- A patron may borrow at most 5 copies.
- Loan period is 14 days.
- A copy reserved for one patron cannot be checked out by another patron.
- A book can be reserved only when no copy is available.
- Returning a copy holds it for the next waiting reservation and notifies that patron.

## Class diagram

```mermaid
classDiagram
    Person <|-- Patron
    Book "1" --> "*" BookItem
    LibraryBranch "1" --> "*" BookItem
    Patron "1" --> "*" Loan
    BookItem "1" --> "*" Loan
    Patron "1" --> "*" Reservation
    Book "1" --> "*" Reservation

    BookService --> BookRepository
    BookService --> BookItemRepository
    BookService --> BranchRepository
    BookService --> BookSearchStrategy
    PatronService --> PatronRepository
    PatronService --> LoanRepository
    LendingService --> PatronRepository
    LendingService --> BookItemRepository
    LendingService --> LoanRepository
    LendingService --> ReservationService
    InventoryService --> BookItemRepository
    BranchService --> BranchRepository
    BranchService --> BookItemRepository
    BranchService --> TransferRepository
    ReservationService --> ReservationRepository
    ReservationService --> LibraryEventPublisher
    RecommendationService --> RecommendationStrategy
    LibraryEventPublisher --> BookAvailableObserver
    LibraryFactory ..> BookSearchStrategy
    LibraryFactory ..> RecommendationStrategy
    Main --> LibrarySystem
    LibrarySystem --> BookService
    LibrarySystem --> PatronService
    LibrarySystem --> LendingService
    LibrarySystem --> InventoryService
    LibrarySystem --> BranchService
    LibrarySystem --> ReservationService
    LibrarySystem --> RecommendationService

    class Person {
        -String id
        -String name
        -String email
        -String phone
        +getRole() String
    }

    class Patron {
        -Set~Integer~ currentCopyIds
        -Set~String~ preferredAuthors
        -Set~String~ preferredGenres
        -List~String~ notifications
        +recordCheckout()
        +recordReturn()
    }

    class Book {
        -String title
        -String author
        -String isbn
        -Year publicationYear
        -String genre
    }

    class BookItem {
        -int copyId
        -String branchId
        -BookStatus status
        +checkout()
        +markReturned()
        +holdForReservation()
    }

    class Loan {
        -String loanId
        -String patronId
        -int copyId
        -LoanStatus status
        +markReturned()
    }

    class Reservation {
        -String reservationId
        -String patronId
        -String isbn
        -ReservationStatus status
        +markReady()
        +markFulfilled()
    }

    class LibraryBranch {
        -String branchId
        -String name
        -String address
    }

    class BookSearchStrategy {
        <<interface>>
        +search(books, query) List
    }

    class RecommendationStrategy {
        <<interface>>
        +recommend(...) List
    }

    class BookAvailableObserver {
        <<interface>>
        +onBookAvailable(patron, book, copyId)
    }

    class LibraryEventPublisher {
        +subscribe(observer)
        +notifyBookAvailable(...)
    }
```

## Package overview

| Package | Responsibility |
| --- | --- |
| `entity` | Domain models and enums |
| `repository` | In-memory persistence contracts and implementations |
| `service` | Use cases and composition root |
| `search` | Catalog search strategies |
| `recommendation` | Recommendation strategies |
| `notification` | Reservation availability observers |
| `factory` | Object and strategy creation |
| `exception` | Domain errors |
| `util` | Validation, IDs, logging |
| `test` | Manual test runner |
