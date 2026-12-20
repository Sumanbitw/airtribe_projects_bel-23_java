package airtribe.projects.library_management_system.service;

import airtribe.projects.library_management_system.entity.BookItem;
import airtribe.projects.library_management_system.entity.BookStatus;
import airtribe.projects.library_management_system.exception.InvalidDataException;
import airtribe.projects.library_management_system.repository.BookItemRepository;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class InventoryService {

    private final BookItemRepository bookItemRepository;

    public InventoryService(BookItemRepository bookItemRepository) {
        if (bookItemRepository == null) {
            throw new InvalidDataException("Book item repository must not be null");
        }
        this.bookItemRepository = bookItemRepository;
    }

    public List<BookItem> getAvailableCopies() {
        return bookItemRepository.findByStatus(BookStatus.AVAILABLE);
    }

    public List<BookItem> getBorrowedCopies() {
        return bookItemRepository.findByStatus(BookStatus.BORROWED);
    }

    public List<BookItem> getReservedCopies() {
        return bookItemRepository.findByStatus(BookStatus.RESERVED);
    }

    public List<BookItem> getCopiesAtBranch(String branchId) {
        return bookItemRepository.findByBranchId(branchId);
    }

    public Map<BookStatus, Integer> summarize() {
        Map<BookStatus, Integer> summary = new EnumMap<>(BookStatus.class);
        for (BookStatus status : BookStatus.values()) {
            summary.put(status, 0);
        }
        for (BookItem copy : bookItemRepository.findAll()) {
            summary.merge(copy.getStatus(), 1, Integer::sum);
        }
        return summary;
    }

    public boolean hasAvailableCopy(String isbn) {
        return bookItemRepository.findByIsbn(isbn).stream().anyMatch(BookItem::isAvailable);
    }
}
