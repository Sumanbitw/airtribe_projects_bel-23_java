package airtribe.projects.library_management_system.repository;

import airtribe.projects.library_management_system.entity.BookItem;
import airtribe.projects.library_management_system.entity.BookStatus;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryBookItemRepository implements BookItemRepository {

    private final Map<Integer, BookItem> bookItems = new HashMap<>();

    @Override
    public void save(BookItem bookItem) {
        bookItems.put(bookItem.getCopyId(), bookItem);
    }

    @Override
    public Optional<BookItem> findById(int copyId) {
        return Optional.ofNullable(bookItems.get(copyId));
    }

    @Override
    public boolean existsById(int copyId) {
        return bookItems.containsKey(copyId);
    }

    @Override
    public void deleteById(int copyId) {
        bookItems.remove(copyId);
    }

    @Override
    public List<BookItem> findAll() {
        return List.copyOf(bookItems.values());
    }

    @Override
    public List<BookItem> findByIsbn(String isbn) {
        return bookItems.values().stream()
                .filter(item -> item.getBook().getIsbn().equals(isbn))
                .toList();
    }

    @Override
    public List<BookItem> findByBranchId(String branchId) {
        return bookItems.values().stream()
                .filter(item -> item.getBranchId().equals(branchId))
                .toList();
    }

    @Override
    public List<BookItem> findByStatus(BookStatus status) {
        return bookItems.values().stream()
                .filter(item -> item.getStatus() == status)
                .toList();
    }

    @Override
    public int count() {
        return bookItems.size();
    }
}
