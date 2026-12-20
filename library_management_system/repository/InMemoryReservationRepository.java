package airtribe.projects.library_management_system.repository;

import airtribe.projects.library_management_system.entity.Reservation;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryReservationRepository implements ReservationRepository {

    private final Map<String, Reservation> reservations = new HashMap<>();

    @Override
    public void save(Reservation reservation) {
        reservations.put(reservation.getReservationId(), reservation);
    }

    @Override
    public Optional<Reservation> findById(String reservationId) {
        return Optional.ofNullable(reservations.get(reservationId));
    }

    @Override
    public List<Reservation> findOpenByIsbn(String isbn) {
        return reservations.values().stream()
                .filter(reservation -> reservation.getIsbn().equals(isbn) && reservation.isOpen())
                .sorted(Comparator.comparing(Reservation::getCreatedAt))
                .toList();
    }

    @Override
    public Optional<Reservation> findOpenByPatronAndIsbn(String patronId, String isbn) {
        return reservations.values().stream()
                .filter(reservation -> reservation.getPatronId().equals(patronId)
                        && reservation.getIsbn().equals(isbn)
                        && reservation.isOpen())
                .findFirst();
    }

    @Override
    public Optional<Reservation> findReadyByCopyId(int copyId) {
        return reservations.values().stream()
                .filter(reservation -> reservation.getHeldCopyId() != null
                        && reservation.getHeldCopyId() == copyId
                        && reservation.isOpen())
                .findFirst();
    }

    @Override
    public List<Reservation> findByPatronId(String patronId) {
        return reservations.values().stream()
                .filter(reservation -> reservation.getPatronId().equals(patronId))
                .toList();
    }

    @Override
    public List<Reservation> findAll() {
        return List.copyOf(reservations.values());
    }
}
