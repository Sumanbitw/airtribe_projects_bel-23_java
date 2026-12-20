package airtribe.projects.library_management_system.notification;

import airtribe.projects.library_management_system.entity.Book;
import airtribe.projects.library_management_system.entity.Patron;

public class PatronNotificationObserver implements BookAvailableObserver {

    @Override
    public void onBookAvailable(Patron patron, Book book, int copyId) {
        patron.addNotification(
                "Reserved book \"" + book.getTitle() + "\" is ready for pickup as copy " + copyId
        );
    }
}
