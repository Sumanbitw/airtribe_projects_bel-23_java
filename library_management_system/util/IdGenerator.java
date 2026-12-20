package airtribe.projects.library_management_system.util;

import java.util.concurrent.atomic.AtomicInteger;

public final class IdGenerator {

    private static final AtomicInteger COPY_IDS = new AtomicInteger(1);
    private static final AtomicInteger PATRON_IDS = new AtomicInteger(1);
    private static final AtomicInteger BRANCH_IDS = new AtomicInteger(1);
    private static final AtomicInteger LOAN_IDS = new AtomicInteger(1);
    private static final AtomicInteger RESERVATION_IDS = new AtomicInteger(1);
    private static final AtomicInteger TRANSFER_IDS = new AtomicInteger(1);

    private IdGenerator() {
    }

    public static int nextCopyId() {
        return COPY_IDS.getAndIncrement();
    }

    public static String nextPatronId() {
        return "P" + PATRON_IDS.getAndIncrement();
    }

    public static String nextBranchId() {
        return "BR-" + BRANCH_IDS.getAndIncrement();
    }

    public static String nextLoanId() {
        return "L" + LOAN_IDS.getAndIncrement();
    }

    public static String nextReservationId() {
        return "R" + RESERVATION_IDS.getAndIncrement();
    }

    public static String nextTransferId() {
        return "T" + TRANSFER_IDS.getAndIncrement();
    }

    /**
     * Resets counters so tests start from a known sequence.
     */
    public static void reset() {
        COPY_IDS.set(1);
        PATRON_IDS.set(1);
        BRANCH_IDS.set(1);
        LOAN_IDS.set(1);
        RESERVATION_IDS.set(1);
        TRANSFER_IDS.set(1);
    }
}
