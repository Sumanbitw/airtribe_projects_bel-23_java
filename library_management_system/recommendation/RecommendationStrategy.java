package airtribe.projects.library_management_system.recommendation;

import airtribe.projects.library_management_system.entity.Book;
import airtribe.projects.library_management_system.entity.Loan;
import airtribe.projects.library_management_system.entity.Patron;

import java.util.Collection;
import java.util.List;

public interface RecommendationStrategy {

    List<Book> recommend(Patron patron,
                         Collection<Book> catalog,
                         Collection<Loan> patronHistory,
                         Collection<Loan> allLoans,
                         int limit);
}
