package airtribe.projects.library_management_system.service;

import airtribe.projects.library_management_system.entity.BookItem;
import airtribe.projects.library_management_system.entity.BookTransfer;
import airtribe.projects.library_management_system.entity.LibraryBranch;
import airtribe.projects.library_management_system.exception.BusinessRuleException;
import airtribe.projects.library_management_system.exception.InvalidDataException;
import airtribe.projects.library_management_system.exception.NotFoundException;
import airtribe.projects.library_management_system.factory.LibraryFactory;
import airtribe.projects.library_management_system.repository.BookItemRepository;
import airtribe.projects.library_management_system.repository.BranchRepository;
import airtribe.projects.library_management_system.repository.TransferRepository;
import airtribe.projects.library_management_system.util.IdGenerator;
import airtribe.projects.library_management_system.util.LibraryLogger;
import airtribe.projects.library_management_system.util.Validator;

import java.util.List;

public class BranchService {

    private final BranchRepository branchRepository;
    private final BookItemRepository bookItemRepository;
    private final TransferRepository transferRepository;

    public BranchService(BranchRepository branchRepository,
                         BookItemRepository bookItemRepository,
                         TransferRepository transferRepository) {
        if (branchRepository == null || bookItemRepository == null || transferRepository == null) {
            throw new InvalidDataException("Branch dependencies must not be null");
        }
        this.branchRepository = branchRepository;
        this.bookItemRepository = bookItemRepository;
        this.transferRepository = transferRepository;
    }

    public LibraryBranch addBranch(String name, String address) {
        LibraryBranch branch = LibraryFactory.createBranch(name, address);
        branchRepository.save(branch);
        LibraryLogger.info("Created branch " + branch);
        return branch;
    }

    public LibraryBranch addBranch(String branchId, String name, String address) {
        if (branchRepository.existsById(branchId)) {
            throw new BusinessRuleException("Branch already exists: " + branchId);
        }
        LibraryBranch branch = LibraryFactory.createBranch(branchId, name, address);
        branchRepository.save(branch);
        LibraryLogger.info("Created branch " + branch);
        return branch;
    }

    public LibraryBranch getBranch(String branchId) {
        String cleanedId = Validator.requireText(branchId, "Branch id");
        return branchRepository.findById(cleanedId)
                .orElseThrow(() -> new NotFoundException("Branch not found: " + cleanedId));
    }

    public List<LibraryBranch> listBranches() {
        return branchRepository.findAll();
    }

    public BookTransfer transferCopy(int copyId, String destinationBranchId) {
        BookItem copy = bookItemRepository.findById(copyId)
                .orElseThrow(() -> new NotFoundException("Book copy not found: " + copyId));
        LibraryBranch destination = getBranch(destinationBranchId);
        if (copy.getBranchId().equals(destination.getBranchId())) {
            throw new BusinessRuleException("Copy " + copyId + " is already at branch " + destinationBranchId);
        }
        if (!copy.isAvailable()) {
            throw new BusinessRuleException("Only an available copy can be transferred");
        }

        String sourceBranchId = copy.getBranchId();
        copy.markInTransit();
        copy.completeTransfer(destination.getBranchId());
        bookItemRepository.save(copy);

        BookTransfer transfer = new BookTransfer(
                IdGenerator.nextTransferId(),
                copyId,
                sourceBranchId,
                destination.getBranchId()
        );
        transferRepository.save(transfer);
        LibraryLogger.info("Transferred copy " + copyId + " from " + sourceBranchId
                + " to " + destination.getBranchId());
        return transfer;
    }

    public List<BookTransfer> listTransfers() {
        return transferRepository.findAll();
    }
}
