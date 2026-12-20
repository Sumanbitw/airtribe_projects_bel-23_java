package airtribe.projects.library_management_system.repository;

import airtribe.projects.library_management_system.entity.BookItem;
import airtribe.projects.library_management_system.entity.BookStatus;

import java.util.List;
import java.util.Optional;

public interface BookItemRepository {

    void save(BookItem bookItem);

    Optional<BookItem> findById(int copyId);

    boolean existsById(int copyId);

    void deleteById(int copyId);

    List<BookItem> findAll();

    List<BookItem> findByIsbn(String isbn);

    List<BookItem> findByBranchId(String branchId);

    List<BookItem> findByStatus(BookStatus status);

    int count();
}
