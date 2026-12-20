package airtribe.projects.library_management_system.recommendation;

import airtribe.projects.library_management_system.entity.Book;
import airtribe.projects.library_management_system.entity.Loan;
import airtribe.projects.library_management_system.entity.Patron;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Scores unread titles against a patron's declared authors and genres.
 */
public class PreferenceBasedRecommendationStrategy implements RecommendationStrategy {

    @Override
    public List<Book> recommend(Patron patron,
                                Collection<Book> catalog,
                                Collection<Loan> patronHistory,
                                Collection<Loan> allLoans,
                                int limit) {
        Set<String> borrowedIsbns = RecommendationSupport.borrowedIsbns(patronHistory);
        Map<Book, Integer> scores = new HashMap<>();

        for (Book book : catalog) {
            if (borrowedIsbns.contains(book.getIsbn())) {
                continue;
            }
            int score = 0;
            if (containsIgnoreCase(patron.getPreferredAuthors(), book.getAuthor())) {
                score += 4;
            }
            if (containsIgnoreCase(patron.getPreferredGenres(), book.getGenre())) {
                score += 3;
            }
            if (score > 0) {
                scores.put(book, score);
            }
        }
        return RecommendationSupport.topBooks(scores, limit);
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
