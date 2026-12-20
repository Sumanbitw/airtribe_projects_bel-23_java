package airtribe.projects.library_management_system.entity;

import airtribe.projects.library_management_system.util.Validator;

import java.time.LocalDateTime;
import java.util.Objects;

public class BookTransfer {

    private final String transferId;
    private final int copyId;
    private final String fromBranchId;
    private final String toBranchId;
    private final LocalDateTime transferredAt;

    public BookTransfer(String transferId, int copyId, String fromBranchId, String toBranchId) {
        this.transferId = Validator.requireText(transferId, "Transfer id");
        this.copyId = copyId;
        this.fromBranchId = Validator.requireText(fromBranchId, "Source branch id");
        this.toBranchId = Validator.requireText(toBranchId, "Destination branch id");
        this.transferredAt = LocalDateTime.now();
    }

    public String getTransferId() {
        return transferId;
    }

    public int getCopyId() {
        return copyId;
    }

    public String getFromBranchId() {
        return fromBranchId;
    }

    public String getToBranchId() {
        return toBranchId;
    }

    public LocalDateTime getTransferredAt() {
        return transferredAt;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof BookTransfer transfer)) {
            return false;
        }
        return transferId.equals(transfer.transferId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(transferId);
    }

    @Override
    public String toString() {
        return transferId + " | copy=" + copyId
                + " | " + fromBranchId + " -> " + toBranchId;
    }
}
