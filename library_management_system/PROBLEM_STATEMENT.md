# Library Management System

## Overview

The Library Management System is a Java-based project designed to help librarians manage books, patrons, inventory, and lending operations efficiently.

The primary objective is to demonstrate practical knowledge of Object-Oriented Programming (OOP), SOLID principles, design patterns, and Java collections through a clean, modular, and maintainable application.

> **Project scope:** The application will use in-memory data structures. Persistence, databases, and external APIs are outside the scope of this assignment.

## Core Requirements

### 1. Book Management

- Implement a `Book` class with the following attributes:
    - Title
    - Author
    - ISBN
    - Publication year
- Add books to the library inventory.
- Remove books from the inventory.
- Update existing book information.
- Search for books by title, author, or ISBN.

### 2. Patron Management

- Implement a `Patron` class to represent library members.
- Register new patrons.
- Update existing patron information.
- Track and maintain patron borrowing history.

### 3. Lending Process

- Implement book checkout functionality.
- Implement book return functionality.

### 4. Inventory Management

- Track available books.
- Track borrowed books.
- Update book availability after checkout and return operations.

## Optional Extensions

### 1. Multi-Branch Support

- Support multiple library branches.
- Manage book inventory across branches.
- Enable book transfers between branches.

### 2. Reservation System

- Allow patrons to reserve books that are currently checked out.
- Notify patrons when their reserved books become available.

### 3. Recommendation System

- Recommend books based on patron borrowing history and preferences.
- Use appropriate data structures and algorithms to generate recommendations efficiently.

## Technical Requirements

### Object-Oriented Programming (OOP)

Apply the following concepts where appropriate:

- **Encapsulation:** Protect internal state and provide controlled access to data.
- **Abstraction:** Expose essential functionality while hiding implementation details.
- **Inheritance:** Reuse shared behavior where a meaningful inheritance relationship exists.
- **Polymorphism:** Allow different implementations to be used through common interfaces or abstractions.

### SOLID Principles

| Principle | Description |
| --- | --- |
| **S** — Single Responsibility | Each class should have a single responsibility. |
| **O** — Open/Closed | Software entities should be open for extension and closed for modification. |
| **L** — Liskov Substitution | Subtypes should be substitutable for their base types without breaking expected behavior. |
| **I** — Interface Segregation | Prefer small, focused interfaces over large, general-purpose interfaces. |
| **D** — Dependency Inversion | Depend on abstractions rather than concrete implementations. |

### Design Patterns

Implement at least **two relevant design patterns**. Possible choices include:

| Pattern | Potential use case |
| --- | --- |
| Factory | Centralize the creation of books, patrons, or other domain objects where useful. |
| Strategy | Support interchangeable search or recommendation algorithms. |
| Observer | Notify patrons when reserved books become available. |

The specific patterns should be selected based on the needs of the implementation.

### Java Collections

Use appropriate Java collections to manage in-memory data efficiently.

| Collection | Suggested use case |
| --- | --- |
| `List` | Borrowing history and search results. |
| `Set` | Unique identifiers or patron preferences. |
| `Map` | Book and patron lookup by unique identifiers. |
| `Queue` | Reservation waiting lists (optional). |

### Logging

Use a Java logging framework to record important events and errors, including:

- Book creation, updates, and removal.
- Patron registration and updates.
- Book checkout and return operations.
- Inventory changes.
- Invalid operations and errors.

## Implementation Checklist

### Mandatory

- [ ] Book management
- [ ] Book search by title, author, and ISBN
- [ ] Patron management
- [ ] Patron borrowing history
- [ ] Book checkout and return
- [ ] Available and borrowed book tracking
- [ ] OOP concepts
- [ ] SOLID principles
- [ ] At least two design patterns
- [ ] Appropriate Java collections
- [ ] Logging framework
- [ ] Design documentation

### Optional

- [ ] Multi-branch support
- [ ] Book transfers between branches
- [ ] Book reservations
- [ ] Reservation notifications
- [ ] Personalized book recommendations

## Evaluation Criteria

| Criterion | Expected outcome |
| --- | --- |
| Functionality | Correct implementation of all core requirements. |
| OOP and SOLID | Appropriate application of object-oriented concepts and SOLID principles. |
| Design patterns | Meaningful implementation of at least two relevant patterns. |
| Code quality | Clean, readable, organized, and maintainable Java code. |
| Documentation | Clear and complete explanation of the system design. |

## Expected Outcome

A functional, in-memory Java Library Management System that demonstrates sound object-oriented design, efficient use of Java collections, and maintainable software architecture without requiring a database or external services.