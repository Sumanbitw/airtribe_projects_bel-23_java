package airtribe.projects.library_management_system.entity;

import airtribe.projects.library_management_system.util.Validator;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class Patron extends Person {

    private final LocalDate membershipDate;
    private final List<String> loanHistoryIds = new ArrayList<>();
    private final Set<Integer> currentCopyIds = new LinkedHashSet<>();
    private final Set<String> preferredAuthors = new LinkedHashSet<>();
    private final Set<String> preferredGenres = new LinkedHashSet<>();
    private final List<String> notifications = new ArrayList<>();

    public Patron(String id, String name, String email, String phone) {
        super(id, name, email, phone);
        this.membershipDate = LocalDate.now();
    }

    @Override
    public String getRole() {
        return "PATRON";
    }

    public LocalDate getMembershipDate() {
        return membershipDate;
    }

    public List<String> getLoanHistoryIds() {
        return Collections.unmodifiableList(loanHistoryIds);
    }

    public Set<Integer> getCurrentCopyIds() {
        return Collections.unmodifiableSet(currentCopyIds);
    }

    public Set<String> getPreferredAuthors() {
        return Collections.unmodifiableSet(preferredAuthors);
    }

    public Set<String> getPreferredGenres() {
        return Collections.unmodifiableSet(preferredGenres);
    }

    public List<String> getNotifications() {
        return Collections.unmodifiableList(notifications);
    }

    public int getBorrowedCount() {
        return currentCopyIds.size();
    }

    public void recordCheckout(String loanId, int copyId) {
        loanHistoryIds.add(Validator.requireText(loanId, "Loan id"));
        currentCopyIds.add(copyId);
    }

    public void recordReturn(int copyId) {
        currentCopyIds.remove(copyId);
    }

    public void addPreferredAuthor(String author) {
        preferredAuthors.add(Validator.requireText(author, "Preferred author"));
    }

    public void addPreferredGenre(String genre) {
        preferredGenres.add(Validator.requireText(genre, "Preferred genre"));
    }

    public void addNotification(String message) {
        notifications.add(Validator.requireText(message, "Notification"));
    }

    @Override
    public String toString() {
        return getId() + " | " + getName() + " | " + getEmail()
                + " | borrowed=" + currentCopyIds.size();
    }
}
