package airtribe.projects.library_management_system.recommendation;

import airtribe.projects.library_management_system.entity.Book;
import airtribe.projects.library_management_system.entity.Loan;

import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

final class RecommendationSupport {

    private RecommendationSupport() {
    }

    static Set<String> borrowedIsbns(Collection<Loan> loanHistory) {
        Set<String> isbns = new HashSet<>();
        for (Loan loan : loanHistory) {
            isbns.add(loan.getIsbn());
        }
        return isbns;
    }

    static Map<String, Integer> popularityByIsbn(Collection<Loan> allLoans) {
        Map<String, Integer> popularity = new HashMap<>();
        for (Loan loan : allLoans) {
            popularity.merge(loan.getIsbn(), 1, Integer::sum);
        }
        return popularity;
    }

    static boolean matchesIgnoreCase(String left, String right) {
        return left != null && right != null
                && left.toLowerCase(Locale.ROOT).equals(right.toLowerCase(Locale.ROOT));
    }

    static List<Book> topBooks(Map<Book, Integer> scores, int limit) {
        return scores.entrySet().stream()
                .sorted(Comparator
                        .<Map.Entry<Book, Integer>>comparingInt(Map.Entry::getValue)
                        .reversed()
                        .thenComparing(entry -> entry.getKey().getTitle()))
                .limit(limit)
                .map(Map.Entry::getKey)
                .toList();
    }
}
