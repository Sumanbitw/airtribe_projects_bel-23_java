package airtribe.projects.library_management_system.repository;

import airtribe.projects.library_management_system.entity.BookTransfer;

import java.util.List;
import java.util.Optional;

public interface TransferRepository {

    void save(BookTransfer transfer);

    Optional<BookTransfer> findById(String transferId);

    List<BookTransfer> findAll();
}
