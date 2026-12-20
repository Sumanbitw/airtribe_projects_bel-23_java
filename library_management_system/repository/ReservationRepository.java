package airtribe.projects.library_management_system.repository;

import airtribe.projects.library_management_system.entity.Reservation;

import java.util.List;
import java.util.Optional;

public interface ReservationRepository {

    void save(Reservation reservation);

    Optional<Reservation> findById(String reservationId);

    List<Reservation> findOpenByIsbn(String isbn);

    Optional<Reservation> findOpenByPatronAndIsbn(String patronId, String isbn);

    Optional<Reservation> findReadyByCopyId(int copyId);

    List<Reservation> findByPatronId(String patronId);

    List<Reservation> findAll();
}
