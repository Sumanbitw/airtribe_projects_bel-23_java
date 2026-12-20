package airtribe.projects.library_management_system.repository;

import airtribe.projects.library_management_system.entity.Patron;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryPatronRepository implements PatronRepository {

    private final Map<String, Patron> patrons = new HashMap<>();

    @Override
    public void save(Patron patron) {
        patrons.put(patron.getId(), patron);
    }

    @Override
    public Optional<Patron> findById(String patronId) {
        return Optional.ofNullable(patrons.get(patronId));
    }

    @Override
    public Optional<Patron> findByEmail(String email) {
        return patrons.values().stream()
                .filter(patron -> patron.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }

    @Override
    public boolean existsById(String patronId) {
        return patrons.containsKey(patronId);
    }

    @Override
    public List<Patron> findAll() {
        return List.copyOf(patrons.values());
    }

    @Override
    public int count() {
        return patrons.size();
    }
}
