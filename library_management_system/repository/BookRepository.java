package airtribe.projects.library_management_system.repository;

import airtribe.projects.library_management_system.entity.Book;

import java.util.List;
import java.util.Optional;

public interface BookRepository {

    void save(Book book);

    Optional<Book> findByIsbn(String isbn);

    boolean existsByIsbn(String isbn);

    void deleteByIsbn(String isbn);

    List<Book> findAll();

    int count();
}
