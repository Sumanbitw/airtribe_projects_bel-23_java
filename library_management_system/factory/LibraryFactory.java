package airtribe.projects.library_management_system.factory;

import airtribe.projects.library_management_system.entity.Book;
import airtribe.projects.library_management_system.entity.BookItem;
import airtribe.projects.library_management_system.entity.LibraryBranch;
import airtribe.projects.library_management_system.entity.Patron;
import airtribe.projects.library_management_system.entity.RecommendationType;
import airtribe.projects.library_management_system.entity.SearchType;
import airtribe.projects.library_management_system.exception.InvalidDataException;
import airtribe.projects.library_management_system.recommendation.HistoryBasedRecommendationStrategy;
import airtribe.projects.library_management_system.recommendation.HybridRecommendationStrategy;
import airtribe.projects.library_management_system.recommendation.PreferenceBasedRecommendationStrategy;
import airtribe.projects.library_management_system.recommendation.RecommendationStrategy;
import airtribe.projects.library_management_system.search.AuthorSearchStrategy;
import airtribe.projects.library_management_system.search.BookSearchStrategy;
import airtribe.projects.library_management_system.search.IsbnSearchStrategy;
import airtribe.projects.library_management_system.search.TitleSearchStrategy;
import airtribe.projects.library_management_system.util.IdGenerator;
import airtribe.projects.library_management_system.util.Validator;

import java.time.Year;

/**
 * Factory for domain objects and interchangeable strategies.
 */
public final class LibraryFactory {

    private LibraryFactory() {
    }

    public static Book createBook(String title,
                                  String author,
                                  String isbn,
                                  Year publicationYear,
                                  String genre) {
        return new Book(title, author, isbn, publicationYear, genre);
    }

    public static BookItem createBookItem(Book book, String branchId) {
        return new BookItem(IdGenerator.nextCopyId(), book, branchId);
    }

    public static Patron createPatron(String name, String email, String phone) {
        return new Patron(IdGenerator.nextPatronId(), name, email, phone);
    }

    public static LibraryBranch createBranch(String name, String address) {
        return new LibraryBranch(IdGenerator.nextBranchId(), name, address);
    }

    public static LibraryBranch createBranch(String branchId, String name, String address) {
        return new LibraryBranch(branchId, name, address);
    }

    public static BookSearchStrategy searchStrategy(SearchType searchType) {
        if (searchType == null) {
            throw new InvalidDataException("Search type must not be null");
        }
        return switch (searchType) {
            case TITLE -> new TitleSearchStrategy();
            case AUTHOR -> new AuthorSearchStrategy();
            case ISBN -> new IsbnSearchStrategy();
        };
    }

    public static RecommendationStrategy recommendationStrategy(RecommendationType type) {
        RecommendationType resolved = type == null ? RecommendationType.HYBRID : type;
        return switch (resolved) {
            case HISTORY -> new HistoryBasedRecommendationStrategy();
            case PREFERENCE -> new PreferenceBasedRecommendationStrategy();
            case HYBRID -> new HybridRecommendationStrategy();
        };
    }

    public static String requireBranchId(String branchId) {
        return Validator.requireText(branchId, "Branch id");
    }
}
