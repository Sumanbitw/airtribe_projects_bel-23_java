package airtribe.projects.library_management_system.util;

import airtribe.projects.library_management_system.constants.LibraryConstants;

import java.util.logging.ConsoleHandler;
import java.util.logging.Formatter;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

/**
 * Thin wrapper around {@link java.util.logging} so services can log events
 * without depending on handler setup.
 */
public final class LibraryLogger {

    private static final Logger LOGGER = Logger.getLogger(LibraryConstants.LOGGER_NAME);

    static {
        LOGGER.setUseParentHandlers(false);
        LOGGER.setLevel(Level.INFO);
        ConsoleHandler handler = new ConsoleHandler();
        handler.setLevel(Level.INFO);
        handler.setFormatter(new Formatter() {
            @Override
            public String format(LogRecord record) {
                return "[" + record.getLevel() + "] " + record.getMessage() + System.lineSeparator();
            }
        });
        LOGGER.addHandler(handler);
    }

    private LibraryLogger() {
    }

    public static void info(String message) {
        LOGGER.info(message);
    }

    public static void warn(String message) {
        LOGGER.warning(message);
    }

    public static void error(String message) {
        LOGGER.severe(message);
    }

    public static void error(String message, Throwable throwable) {
        LOGGER.log(Level.SEVERE, message, throwable);
    }
}
