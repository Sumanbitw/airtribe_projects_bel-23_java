package airtribe.projects.library_management_system.repository;

import airtribe.projects.library_management_system.entity.Patron;

import java.util.List;
import java.util.Optional;

public interface PatronRepository {

    void save(Patron patron);

    Optional<Patron> findById(String patronId);

    Optional<Patron> findByEmail(String email);

    boolean existsById(String patronId);

    List<Patron> findAll();

    int count();
}
