package airtribe.projects.library_management_system.notification;

import airtribe.projects.library_management_system.entity.Book;
import airtribe.projects.library_management_system.entity.Patron;
import airtribe.projects.library_management_system.util.LibraryLogger;

public class LoggingObserver implements BookAvailableObserver {

    @Override
    public void onBookAvailable(Patron patron, Book book, int copyId) {
        LibraryLogger.info(
                "Notified patron " + patron.getId()
                        + " that \"" + book.getTitle()
                        + "\" is available as copy " + copyId
        );
    }
}
