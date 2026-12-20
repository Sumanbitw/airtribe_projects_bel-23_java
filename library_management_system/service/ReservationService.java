package airtribe.projects.library_management_system.service;

import airtribe.projects.library_management_system.entity.Book;
import airtribe.projects.library_management_system.entity.BookItem;
import airtribe.projects.library_management_system.entity.BookStatus;
import airtribe.projects.library_management_system.entity.Patron;
import airtribe.projects.library_management_system.entity.Reservation;
import airtribe.projects.library_management_system.entity.ReservationStatus;
import airtribe.projects.library_management_system.exception.BusinessRuleException;
import airtribe.projects.library_management_system.exception.InvalidDataException;
import airtribe.projects.library_management_system.exception.NotFoundException;
import airtribe.projects.library_management_system.notification.LibraryEventPublisher;
import airtribe.projects.library_management_system.repository.BookItemRepository;
import airtribe.projects.library_management_system.repository.BookRepository;
import airtribe.projects.library_management_system.repository.PatronRepository;
import airtribe.projects.library_management_system.repository.ReservationRepository;
import airtribe.projects.library_management_system.util.IdGenerator;
import airtribe.projects.library_management_system.util.LibraryLogger;
import airtribe.projects.library_management_system.util.Validator;

import java.util.List;
import java.util.Optional;

public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final PatronRepository patronRepository;
    private final BookRepository bookRepository;
    private final BookItemRepository bookItemRepository;
    private final LibraryEventPublisher eventPublisher;

    public ReservationService(ReservationRepository reservationRepository,
                              PatronRepository patronRepository,
                              BookRepository bookRepository,
                              BookItemRepository bookItemRepository,
                              LibraryEventPublisher eventPublisher) {
        if (reservationRepository == null || patronRepository == null
                || bookRepository == null || bookItemRepository == null
                || eventPublisher == null) {
            throw new InvalidDataException("Reservation dependencies must not be null");
        }
        this.reservationRepository = reservationRepository;
        this.patronRepository = patronRepository;
        this.bookRepository = bookRepository;
        this.bookItemRepository = bookItemRepository;
        this.eventPublisher = eventPublisher;
    }

    public Reservation reserveBook(String patronId, String isbn) {
        Patron patron = requirePatron(patronId);
        Book book = requireBook(isbn);

        if (reservationRepository.findOpenByPatronAndIsbn(patron.getId(), book.getIsbn()).isPresent()) {
            throw new BusinessRuleException("Patron already has an open reservation for this book");
        }
        boolean alreadyBorrowed = bookItemRepository.findByIsbn(book.getIsbn()).stream()
                .anyMatch(copy -> patron.getId().equals(copy.getBorrowedByPatronId()));
        if (alreadyBorrowed) {
            throw new BusinessRuleException("Patron already has a copy of this book checked out");
        }
        boolean anyAvailable = bookItemRepository.findByIsbn(book.getIsbn()).stream()
                .anyMatch(BookItem::isAvailable);
        if (anyAvailable) {
            throw new BusinessRuleException("Book is currently available; checkout instead of reserving");
        }

        Reservation reservation = new Reservation(
                IdGenerator.nextReservationId(),
                patron.getId(),
                book.getIsbn()
        );
        reservationRepository.save(reservation);
        LibraryLogger.info(
                "Patron " + patron.getId() + " reserved ISBN " + book.getIsbn()
                        + " as " + reservation.getReservationId()
        );
        return reservation;
    }

    public void cancelReservation(String reservationId) {
        Reservation reservation = getReservation(reservationId);
        Integer heldCopyId = reservation.getHeldCopyId();
        reservation.cancel();
        reservationRepository.save(reservation);
        if (heldCopyId != null) {
            bookItemRepository.findById(heldCopyId).ifPresent(copy -> {
                if (copy.getStatus() == BookStatus.RESERVED) {
                    copy.releaseReservationHold();
                    bookItemRepository.save(copy);
                    assignAvailableCopyToNextWaiter(copy);
                }
            });
        }
        LibraryLogger.info("Cancelled reservation " + reservationId);
    }

    public void onCopyReturned(BookItem copy) {
        assignAvailableCopyToNextWaiter(copy);
    }

    public void fulfillIfReady(String patronId, int copyId) {
        reservationRepository.findReadyByCopyId(copyId)
                .filter(reservation -> reservation.getPatronId().equals(patronId))
                .ifPresent(reservation -> {
                    reservation.markFulfilled();
                    reservationRepository.save(reservation);
                    LibraryLogger.info("Fulfilled reservation " + reservation.getReservationId());
                });
    }

    public Reservation getReservation(String reservationId) {
        String cleanedId = Validator.requireText(reservationId, "Reservation id");
        return reservationRepository.findById(cleanedId)
                .orElseThrow(() -> new NotFoundException("Reservation not found: " + cleanedId));
    }

    public List<Reservation> listReservations() {
        return reservationRepository.findAll();
    }

    public List<Reservation> getPatronReservations(String patronId) {
        requirePatron(patronId);
        return reservationRepository.findByPatronId(patronId);
    }

    private void assignAvailableCopyToNextWaiter(BookItem copy) {
        if (!copy.isAvailable()) {
            return;
        }
        Optional<Reservation> nextWaiting = reservationRepository.findOpenByIsbn(copy.getBook().getIsbn())
                .stream()
                .filter(reservation -> reservation.getStatus() == ReservationStatus.WAITING)
                .findFirst();
        if (nextWaiting.isEmpty()) {
            return;
        }

        Reservation reservation = nextWaiting.get();
        Patron patron = requirePatron(reservation.getPatronId());
        copy.holdForReservation(patron.getId());
        reservation.markReady(copy.getCopyId());
        bookItemRepository.save(copy);
        reservationRepository.save(reservation);
        eventPublisher.notifyBookAvailable(patron, copy.getBook(), copy.getCopyId());
        LibraryLogger.info(
                "Held copy " + copy.getCopyId() + " for reservation " + reservation.getReservationId()
        );
    }

    private Patron requirePatron(String patronId) {
        String cleanedId = Validator.requireText(patronId, "Patron id");
        return patronRepository.findById(cleanedId)
                .orElseThrow(() -> new NotFoundException("Patron not found: " + cleanedId));
    }

    private Book requireBook(String isbn) {
        String normalizedIsbn = Validator.normalizeIsbn(isbn);
        return bookRepository.findByIsbn(normalizedIsbn)
                .orElseThrow(() -> new NotFoundException("Book not found for ISBN " + normalizedIsbn));
    }
}
