package airtribe.projects.library_management_system.entity;

import airtribe.projects.library_management_system.exception.BusinessRuleException;
import airtribe.projects.library_management_system.util.Validator;

import java.time.LocalDateTime;
import java.util.Objects;

public class Reservation {

    private final String reservationId;
    private final String patronId;
    private final String isbn;
    private final LocalDateTime createdAt;
    private ReservationStatus status;
    private Integer heldCopyId;

    public Reservation(String reservationId, String patronId, String isbn) {
        this.reservationId = Validator.requireText(reservationId, "Reservation id");
        this.patronId = Validator.requireText(patronId, "Patron id");
        this.isbn = Validator.requireText(isbn, "ISBN");
        this.createdAt = LocalDateTime.now();
        this.status = ReservationStatus.WAITING;
    }

    public String getReservationId() {
        return reservationId;
    }

    public String getPatronId() {
        return patronId;
    }

    public String getIsbn() {
        return isbn;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public Integer getHeldCopyId() {
        return heldCopyId;
    }

    public boolean isOpen() {
        return status == ReservationStatus.WAITING || status == ReservationStatus.READY;
    }

    public void markReady(int copyId) {
        if (status != ReservationStatus.WAITING) {
            throw new BusinessRuleException("Only a waiting reservation can become ready");
        }
        this.heldCopyId = copyId;
        this.status = ReservationStatus.READY;
    }

    public void markFulfilled() {
        if (status != ReservationStatus.READY) {
            throw new BusinessRuleException("Only a ready reservation can be fulfilled");
        }
        this.status = ReservationStatus.FULFILLED;
    }

    public void cancel() {
        if (!isOpen()) {
            throw new BusinessRuleException("Reservation " + reservationId + " is already closed");
        }
        this.status = ReservationStatus.CANCELLED;
        this.heldCopyId = null;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Reservation reservation)) {
            return false;
        }
        return reservationId.equals(reservation.reservationId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(reservationId);
    }

    @Override
    public String toString() {
        return reservationId + " | patron=" + patronId + " | isbn=" + isbn
                + " | " + status
                + (heldCopyId == null ? "" : " | copy=" + heldCopyId);
    }
}
