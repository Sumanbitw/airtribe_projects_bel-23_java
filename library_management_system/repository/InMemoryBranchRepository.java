package airtribe.projects.library_management_system.repository;

import airtribe.projects.library_management_system.entity.LibraryBranch;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryBranchRepository implements BranchRepository {

    private final Map<String, LibraryBranch> branches = new HashMap<>();

    @Override
    public void save(LibraryBranch branch) {
        branches.put(branch.getBranchId(), branch);
    }

    @Override
    public Optional<LibraryBranch> findById(String branchId) {
        return Optional.ofNullable(branches.get(branchId));
    }

    @Override
    public boolean existsById(String branchId) {
        return branches.containsKey(branchId);
    }

    @Override
    public List<LibraryBranch> findAll() {
        return List.copyOf(branches.values());
    }

    @Override
    public int count() {
        return branches.size();
    }
}
