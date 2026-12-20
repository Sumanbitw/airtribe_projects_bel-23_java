package airtribe.projects.library_management_system.service;

import airtribe.projects.library_management_system.constants.LibraryConstants;
import airtribe.projects.library_management_system.entity.Book;
import airtribe.projects.library_management_system.entity.Patron;
import airtribe.projects.library_management_system.entity.RecommendationType;
import airtribe.projects.library_management_system.exception.InvalidDataException;
import airtribe.projects.library_management_system.exception.NotFoundException;
import airtribe.projects.library_management_system.factory.LibraryFactory;
import airtribe.projects.library_management_system.recommendation.RecommendationStrategy;
import airtribe.projects.library_management_system.repository.BookRepository;
import airtribe.projects.library_management_system.repository.LoanRepository;
import airtribe.projects.library_management_system.repository.PatronRepository;
import airtribe.projects.library_management_system.util.LibraryLogger;
import airtribe.projects.library_management_system.util.Validator;

import java.util.List;

public class RecommendationService {

    private final PatronRepository patronRepository;
    private final BookRepository bookRepository;
    private final LoanRepository loanRepository;

    public RecommendationService(PatronRepository patronRepository,
                                 BookRepository bookRepository,
                                 LoanRepository loanRepository) {
        if (patronRepository == null || bookRepository == null || loanRepository == null) {
            throw new InvalidDataException("Recommendation dependencies must not be null");
        }
        this.patronRepository = patronRepository;
        this.bookRepository = bookRepository;
        this.loanRepository = loanRepository;
    }

    public List<Book> recommend(String patronId, RecommendationType type, int limit) {
        String cleanedId = Validator.requireText(patronId, "Patron id");
        Patron patron = patronRepository.findById(cleanedId)
                .orElseThrow(() -> new NotFoundException("Patron not found: " + cleanedId));
        int resolvedLimit = limit <= 0 ? LibraryConstants.DEFAULT_RECOMMENDATION_LIMIT : limit;
        RecommendationType resolvedType = type == null ? RecommendationType.HYBRID : type;
        RecommendationStrategy strategy = LibraryFactory.recommendationStrategy(resolvedType);

        List<Book> recommendations = strategy.recommend(
                patron,
                bookRepository.findAll(),
                loanRepository.findByPatronId(patron.getId()),
                loanRepository.findAll(),
                resolvedLimit
        );
        LibraryLogger.info(
                "Generated " + recommendations.size() + " " + resolvedType
                        + " recommendation(s) for patron " + patron.getId()
        );
        return recommendations;
    }
}
