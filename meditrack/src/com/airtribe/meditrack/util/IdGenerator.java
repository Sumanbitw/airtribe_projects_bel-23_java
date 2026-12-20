package com.airtribe.meditrack.util;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Application-wide ID generator. Counters are static and initialized in a static block.
 * {@link AtomicInteger} keeps increments safe if more than one thread requests an id.
 */
public final class IdGenerator {

    private static final AtomicInteger PATIENT_COUNTER;
    private static final AtomicInteger DOCTOR_COUNTER;
    private static final AtomicInteger APPOINTMENT_COUNTER;
    private static final AtomicInteger BILL_COUNTER;

    static {
        PATIENT_COUNTER = new AtomicInteger(1);
        DOCTOR_COUNTER = new AtomicInteger(1);
        APPOINTMENT_COUNTER = new AtomicInteger(1);
        BILL_COUNTER = new AtomicInteger(1);
    }

    private IdGenerator() {
    }

    public static synchronized String nextPatientId() {
        return "P" + PATIENT_COUNTER.getAndIncrement();
    }

    public static synchronized String nextDoctorId() {
        return "D" + DOCTOR_COUNTER.getAndIncrement();
    }

    public static synchronized String nextAppointmentId() {
        return "A" + APPOINTMENT_COUNTER.getAndIncrement();
    }

    public static synchronized String nextBillId() {
        return "B" + BILL_COUNTER.getAndIncrement();
    }

    /**
     * After loading persisted records, move counters past the highest used numeric suffix.
     */
    public static synchronized void syncFromExistingId(String id) {
        if (id == null || id.length() < 2) {
            return;
        }
        char prefix = id.charAt(0);
        int value;
        try {
            value = Integer.parseInt(id.substring(1));
        } catch (NumberFormatException e) {
            return;
        }
        int next = value + 1;
        switch (prefix) {
            case 'P':
                PATIENT_COUNTER.updateAndGet(current -> Math.max(current, next));
                break;
            case 'D':
                DOCTOR_COUNTER.updateAndGet(current -> Math.max(current, next));
                break;
            case 'A':
                APPOINTMENT_COUNTER.updateAndGet(current -> Math.max(current, next));
                break;
            case 'B':
                BILL_COUNTER.updateAndGet(current -> Math.max(current, next));
                break;
            default:
                break;
        }
    }
}
