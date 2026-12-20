package airtribe.projects.library_management_system.search;

import airtribe.projects.library_management_system.entity.Book;

import java.util.Collection;
import java.util.List;
import java.util.Locale;

public class AuthorSearchStrategy implements BookSearchStrategy {

    @Override
    public List<Book> search(Collection<Book> books, String query) {
        String needle = query.toLowerCase(Locale.ROOT);
        return books.stream()
                .filter(book -> book.getAuthor().toLowerCase(Locale.ROOT).contains(needle))
                .toList();
    }
}
