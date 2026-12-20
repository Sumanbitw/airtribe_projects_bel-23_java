package airtribe.projects.library_management_system.service;

import airtribe.projects.library_management_system.entity.Loan;
import airtribe.projects.library_management_system.entity.Patron;
import airtribe.projects.library_management_system.exception.BusinessRuleException;
import airtribe.projects.library_management_system.exception.InvalidDataException;
import airtribe.projects.library_management_system.exception.NotFoundException;
import airtribe.projects.library_management_system.factory.LibraryFactory;
import airtribe.projects.library_management_system.repository.LoanRepository;
import airtribe.projects.library_management_system.repository.PatronRepository;
import airtribe.projects.library_management_system.util.LibraryLogger;
import airtribe.projects.library_management_system.util.Validator;

import java.util.List;

public class PatronService {

    private final PatronRepository patronRepository;
    private final LoanRepository loanRepository;

    public PatronService(PatronRepository patronRepository, LoanRepository loanRepository) {
        if (patronRepository == null || loanRepository == null) {
            throw new InvalidDataException("Repositories must not be null");
        }
        this.patronRepository = patronRepository;
        this.loanRepository = loanRepository;
    }

    public Patron registerPatron(String name, String email, String phone) {
        String cleanedEmail = Validator.requireEmail(email);
        if (patronRepository.findByEmail(cleanedEmail).isPresent()) {
            throw new BusinessRuleException("A patron with email " + cleanedEmail + " already exists");
        }
        Patron patron = LibraryFactory.createPatron(name, cleanedEmail, phone);
        patronRepository.save(patron);
        LibraryLogger.info("Registered patron " + patron.getId() + " (" + patron.getName() + ")");
        return patron;
    }

    public Patron updatePatron(String patronId, String name, String email, String phone) {
        Patron patron = getPatron(patronId);
        String cleanedEmail = Validator.requireEmail(email);
        patronRepository.findByEmail(cleanedEmail)
                .filter(existing -> !existing.getId().equals(patron.getId()))
                .ifPresent(existing -> {
                    throw new BusinessRuleException("A patron with email " + cleanedEmail + " already exists");
                });
        patron.setName(name);
        patron.setEmail(cleanedEmail);
        patron.setPhone(phone);
        patronRepository.save(patron);
        LibraryLogger.info("Updated patron " + patron.getId());
        return patron;
    }

    public void addPreferredAuthor(String patronId, String author) {
        Patron patron = getPatron(patronId);
        patron.addPreferredAuthor(author);
        patronRepository.save(patron);
    }

    public void addPreferredGenre(String patronId, String genre) {
        Patron patron = getPatron(patronId);
        patron.addPreferredGenre(genre);
        patronRepository.save(patron);
    }

    public List<Loan> getBorrowingHistory(String patronId) {
        getPatron(patronId);
        return loanRepository.findByPatronId(patronId);
    }

    public Patron getPatron(String patronId) {
        String cleanedId = Validator.requireText(patronId, "Patron id");
        return patronRepository.findById(cleanedId)
                .orElseThrow(() -> new NotFoundException("Patron not found: " + cleanedId));
    }

    public List<Patron> listPatrons() {
        return patronRepository.findAll();
    }
}
