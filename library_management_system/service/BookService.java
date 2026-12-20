package airtribe.projects.library_management_system.service;

import airtribe.projects.library_management_system.entity.Book;
import airtribe.projects.library_management_system.entity.BookItem;
import airtribe.projects.library_management_system.entity.SearchType;
import airtribe.projects.library_management_system.exception.BusinessRuleException;
import airtribe.projects.library_management_system.exception.InvalidDataException;
import airtribe.projects.library_management_system.exception.NotFoundException;
import airtribe.projects.library_management_system.factory.LibraryFactory;
import airtribe.projects.library_management_system.repository.BookItemRepository;
import airtribe.projects.library_management_system.repository.BookRepository;
import airtribe.projects.library_management_system.repository.BranchRepository;
import airtribe.projects.library_management_system.search.BookSearchStrategy;
import airtribe.projects.library_management_system.util.LibraryLogger;
import airtribe.projects.library_management_system.util.Validator;

import java.time.Year;
import java.util.ArrayList;
import java.util.List;

public class BookService {

    private final BookRepository bookRepository;
    private final BookItemRepository bookItemRepository;
    private final BranchRepository branchRepository;

    public BookService(BookRepository bookRepository,
                       BookItemRepository bookItemRepository,
                       BranchRepository branchRepository) {
        if (bookRepository == null || bookItemRepository == null || branchRepository == null) {
            throw new InvalidDataException("Repositories must not be null");
        }
        this.bookRepository = bookRepository;
        this.bookItemRepository = bookItemRepository;
        this.branchRepository = branchRepository;
    }

    public List<BookItem> addBook(String title,
                                  String author,
                                  String isbn,
                                  Year publicationYear,
                                  String genre,
                                  String branchId,
                                  int quantity) {
        Validator.requirePositive(quantity, "Quantity");
        String resolvedBranchId = requireExistingBranch(branchId);
        String normalizedIsbn = Validator.normalizeIsbn(isbn);

        Book book = bookRepository.findByIsbn(normalizedIsbn)
                .orElseGet(() -> {
                    Book created = LibraryFactory.createBook(
                            title, author, normalizedIsbn, publicationYear, genre
                    );
                    bookRepository.save(created);
                    LibraryLogger.info("Created catalog book " + created);
                    return created;
                });

        List<BookItem> addedItems = new ArrayList<>();
        for (int i = 0; i < quantity; i++) {
            BookItem bookItem = LibraryFactory.createBookItem(book, resolvedBranchId);
            bookItemRepository.save(bookItem);
            addedItems.add(bookItem);
        }
        LibraryLogger.info(
                "Added " + quantity + " copy(ies) of ISBN " + normalizedIsbn
                        + " at branch " + resolvedBranchId
        );
        return List.copyOf(addedItems);
    }

    public Book updateBook(String isbn,
                           String title,
                           String author,
                           Year publicationYear,
                           String genre) {
        Book book = getBook(isbn);
        book.setTitle(title);
        book.setAuthor(author);
        book.setPublicationYear(publicationYear);
        book.setGenre(genre);
        bookRepository.save(book);
        LibraryLogger.info("Updated catalog book " + book);
        return book;
    }

    public void removeBook(String isbn) {
        Book book = getBook(isbn);
        List<BookItem> copies = bookItemRepository.findByIsbn(book.getIsbn());
        boolean anyUnavailable = copies.stream().anyMatch(copy -> !copy.isAvailable());
        if (anyUnavailable) {
            throw new BusinessRuleException(
                    "Cannot remove ISBN " + book.getIsbn() + " while copies are borrowed, reserved, or in transit"
            );
        }
        for (BookItem copy : copies) {
            bookItemRepository.deleteById(copy.getCopyId());
        }
        bookRepository.deleteByIsbn(book.getIsbn());
        LibraryLogger.info("Removed book " + book.getIsbn() + " and " + copies.size() + " copy(ies)");
    }

    public void removeCopy(int copyId) {
        BookItem copy = getCopy(copyId);
        if (!copy.isAvailable()) {
            throw new BusinessRuleException("Cannot remove copy " + copyId + " unless it is available");
        }
        bookItemRepository.deleteById(copyId);
        if (bookItemRepository.findByIsbn(copy.getBook().getIsbn()).isEmpty()) {
            bookRepository.deleteByIsbn(copy.getBook().getIsbn());
        }
        LibraryLogger.info("Removed copy " + copyId);
    }

    public List<Book> search(SearchType searchType, String query) {
        String cleanedQuery = Validator.requireText(query, "Search query");
        BookSearchStrategy strategy = LibraryFactory.searchStrategy(searchType);
        List<Book> matches = strategy.search(bookRepository.findAll(), cleanedQuery);
        LibraryLogger.info("Search by " + searchType + " for \"" + cleanedQuery + "\" found " + matches.size());
        return matches;
    }

    public Book getBook(String isbn) {
        String normalizedIsbn = Validator.normalizeIsbn(isbn);
        return bookRepository.findByIsbn(normalizedIsbn)
                .orElseThrow(() -> new NotFoundException("Book not found for ISBN " + normalizedIsbn));
    }

    public BookItem getCopy(int copyId) {
        return bookItemRepository.findById(copyId)
                .orElseThrow(() -> new NotFoundException("Book copy not found: " + copyId));
    }

    public List<Book> listBooks() {
        return bookRepository.findAll();
    }

    public List<BookItem> listCopies() {
        return bookItemRepository.findAll();
    }

    private String requireExistingBranch(String branchId) {
        String resolvedBranchId = LibraryFactory.requireBranchId(branchId);
        if (!branchRepository.existsById(resolvedBranchId)) {
            throw new NotFoundException("Branch not found: " + resolvedBranchId);
        }
        return resolvedBranchId;
    }
}
