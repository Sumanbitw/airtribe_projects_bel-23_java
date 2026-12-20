package airtribe.projects.library_management_system.entity;

import airtribe.projects.library_management_system.util.Validator;

import java.util.Objects;

public class LibraryBranch {

    private final String branchId;
    private String name;
    private String address;

    public LibraryBranch(String branchId, String name, String address) {
        this.branchId = Validator.requireText(branchId, "Branch id");
        this.name = Validator.requireText(name, "Branch name");
        this.address = Validator.requireText(address, "Branch address");
    }

    public String getBranchId() {
        return branchId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = Validator.requireText(name, "Branch name");
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = Validator.requireText(address, "Branch address");
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof LibraryBranch branch)) {
            return false;
        }
        return branchId.equals(branch.branchId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(branchId);
    }

    @Override
    public String toString() {
        return branchId + " | " + name + " | " + address;
    }
}
