package airtribe.projects.library_management_system.search;

import airtribe.projects.library_management_system.entity.Book;

import java.util.Collection;
import java.util.List;

/**
 * Strategy for locating catalog books. New search modes can be added
 * without changing {@code BookService}.
 */
public interface BookSearchStrategy {

    List<Book> search(Collection<Book> books, String query);
}
