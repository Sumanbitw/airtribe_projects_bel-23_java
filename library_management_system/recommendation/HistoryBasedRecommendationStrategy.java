package airtribe.projects.library_management_system.recommendation;

import airtribe.projects.library_management_system.entity.Book;
import airtribe.projects.library_management_system.entity.Loan;
import airtribe.projects.library_management_system.entity.Patron;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Scores unread titles by overlap with authors and genres from past loans.
 */
public class HistoryBasedRecommendationStrategy implements RecommendationStrategy {

    @Override
    public List<Book> recommend(Patron patron,
                                Collection<Book> catalog,
                                Collection<Loan> patronHistory,
                                Collection<Loan> allLoans,
                                int limit) {
        Map<String, Book> booksByIsbn = indexByIsbn(catalog);
        Set<String> borrowedIsbns = RecommendationSupport.borrowedIsbns(patronHistory);
        Set<String> authors = new HashSet<>();
        Set<String> genres = new HashSet<>();

        for (Loan loan : patronHistory) {
            Book borrowed = booksByIsbn.get(loan.getIsbn());
            if (borrowed != null) {
                authors.add(borrowed.getAuthor());
                genres.add(borrowed.getGenre());
            }
        }

        Map<Book, Integer> scores = new HashMap<>();
        for (Book book : catalog) {
            if (borrowedIsbns.contains(book.getIsbn())) {
                continue;
            }
            int score = 0;
            if (containsIgnoreCase(authors, book.getAuthor())) {
                score += 3;
            }
            if (containsIgnoreCase(genres, book.getGenre())) {
                score += 2;
            }
            if (score > 0) {
                scores.put(book, score);
            }
        }
        return RecommendationSupport.topBooks(scores, limit);
    }

    private static Map<String, Book> indexByIsbn(Collection<Book> catalog) {
        Map<String, Book> booksByIsbn = new HashMap<>();
        for (Book book : catalog) {
            booksByIsbn.put(book.getIsbn(), book);
        }
        return booksByIsbn;
    }

    private static boolean containsIgnoreCase(Set<String> values, String candidate) {
        for (String value : values) {
            if (RecommendationSupport.matchesIgnoreCase(value, candidate)) {
                return true;
            }
        }
        return false;
    }
}
