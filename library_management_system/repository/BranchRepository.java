package airtribe.projects.library_management_system.repository;

import airtribe.projects.library_management_system.entity.LibraryBranch;

import java.util.List;
import java.util.Optional;

public interface BranchRepository {

    void save(LibraryBranch branch);

    Optional<LibraryBranch> findById(String branchId);

    boolean existsById(String branchId);

    List<LibraryBranch> findAll();

    int count();
}
