package airtribe.projects.library_management_system.util;

import airtribe.projects.library_management_system.exception.InvalidDataException;

import java.time.Year;
import java.util.regex.Pattern;

public final class Validator {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    private static final Pattern ISBN_PATTERN =
            Pattern.compile("^(?:\\d{9}[\\dXx]|\\d{13})$");

    private Validator() {
    }

    public static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new InvalidDataException(fieldName + " must not be null or blank");
        }
        return value.trim();
    }

    public static String normalizeIsbn(String isbn) {
        String cleaned = requireText(isbn, "ISBN").replace("-", "").replace(" ", "");
        if (!ISBN_PATTERN.matcher(cleaned).matches()) {
            throw new InvalidDataException("ISBN must be 10 or 13 characters after removing hyphens");
        }
        return cleaned.toUpperCase();
    }

    public static Year requirePublicationYear(Year publicationYear) {
        if (publicationYear == null) {
            throw new InvalidDataException("Publication year must not be null");
        }
        if (publicationYear.getValue() <= 0 || publicationYear.isAfter(Year.now())) {
            throw new InvalidDataException("Invalid publication year: " + publicationYear);
        }
        return publicationYear;
    }

    public static String requireEmail(String email) {
        String cleaned = requireText(email, "Email");
        if (!EMAIL_PATTERN.matcher(cleaned).matches()) {
            throw new InvalidDataException("Invalid email: " + cleaned);
        }
        return cleaned.toLowerCase();
    }

    public static int requirePositive(int value, String fieldName) {
        if (value <= 0) {
            throw new InvalidDataException(fieldName + " must be greater than zero");
        }
        return value;
    }
}
