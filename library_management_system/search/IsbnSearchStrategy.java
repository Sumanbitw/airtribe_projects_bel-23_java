package airtribe.projects.library_management_system.search;

import airtribe.projects.library_management_system.entity.Book;
import airtribe.projects.library_management_system.util.Validator;

import java.util.Collection;
import java.util.List;

public class IsbnSearchStrategy implements BookSearchStrategy {

    @Override
    public List<Book> search(Collection<Book> books, String query) {
        String isbn = Validator.normalizeIsbn(query);
        return books.stream()
                .filter(book -> book.getIsbn().equals(isbn))
                .toList();
    }
}
