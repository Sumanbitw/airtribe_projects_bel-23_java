package airtribe.projects.library_management_system.notification;

import airtribe.projects.library_management_system.entity.Book;
import airtribe.projects.library_management_system.entity.Patron;

/**
 * Observer notified when a reserved book becomes available for pickup.
 */
public interface BookAvailableObserver {

    void onBookAvailable(Patron patron, Book book, int copyId);
}
