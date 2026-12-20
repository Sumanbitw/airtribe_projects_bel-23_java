package airtribe.projects.library_management_system.notification;

import airtribe.projects.library_management_system.entity.Book;
import airtribe.projects.library_management_system.entity.Patron;

import java.util.ArrayList;
import java.util.List;

/**
 * Subject in the Observer pattern. Reservation flow publishes availability
 * events; listeners decide how to deliver them.
 */
public class LibraryEventPublisher {

    private final List<BookAvailableObserver> observers = new ArrayList<>();

    public void subscribe(BookAvailableObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void unsubscribe(BookAvailableObserver observer) {
        observers.remove(observer);
    }

    public void notifyBookAvailable(Patron patron, Book book, int copyId) {
        for (BookAvailableObserver observer : List.copyOf(observers)) {
            observer.onBookAvailable(patron, book, copyId);
        }
    }
}
