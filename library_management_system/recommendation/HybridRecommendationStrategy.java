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
 * Combines borrowing history, declared preferences, and overall popularity.
 */
public class HybridRecommendationStrategy implements RecommendationStrategy {

    private final HistoryBasedRecommendationStrategy historyStrategy =
            new HistoryBasedRecommendationStrategy();
    private final PreferenceBasedRecommendationStrategy preferenceStrategy =
            new PreferenceBasedRecommendationStrategy();

    @Override
    public List<Book> recommend(Patron patron,
                                Collection<Book> catalog,
                                Collection<Loan> patronHistory,
                                Collection<Loan> allLoans,
                                int limit) {
        Map<Book, Integer> scores = new HashMap<>();
        addRankedScores(
                scores,
                historyStrategy.recommend(patron, catalog, patronHistory, allLoans, catalog.size()),
                2
        );
        addRankedScores(
                scores,
                preferenceStrategy.recommend(patron, catalog, patronHistory, allLoans, catalog.size()),
                3
        );

        Set<String> borrowedIsbns = RecommendationSupport.borrowedIsbns(patronHistory);
        Map<String, Integer> popularity = RecommendationSupport.popularityByIsbn(allLoans);
        for (Book book : catalog) {
            if (borrowedIsbns.contains(book.getIsbn())) {
                continue;
            }
            int popularityScore = popularity.getOrDefault(book.getIsbn(), 0);
            if (popularityScore > 0 || scores.containsKey(book)) {
                scores.merge(book, popularityScore, Integer::sum);
            }
        }

        if (scores.isEmpty()) {
            return catalog.stream()
                    .filter(book -> !borrowedIsbns.contains(book.getIsbn()))
                    .sorted((left, right) -> left.getTitle().compareToIgnoreCase(right.getTitle()))
                    .limit(limit)
                    .toList();
        }
        return RecommendationSupport.topBooks(scores, limit);
    }

    private static void addRankedScores(Map<Book, Integer> scores, List<Book> ranked, int weight) {
        int rankScore = ranked.size();
        Set<Book> seen = new HashSet<>();
        for (Book book : ranked) {
            if (seen.add(book)) {
                scores.merge(book, rankScore * weight, Integer::sum);
                rankScore--;
            }
        }
    }
}
