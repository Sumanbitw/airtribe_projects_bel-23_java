package airtribe.projects.library_management_system.repository;

import airtribe.projects.library_management_system.entity.BookTransfer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryTransferRepository implements TransferRepository {

    private final Map<String, BookTransfer> transfers = new HashMap<>();

    @Override
    public void save(BookTransfer transfer) {
        transfers.put(transfer.getTransferId(), transfer);
    }

    @Override
    public Optional<BookTransfer> findById(String transferId) {
        return Optional.ofNullable(transfers.get(transferId));
    }

    @Override
    public List<BookTransfer> findAll() {
        return List.copyOf(transfers.values());
    }
}
