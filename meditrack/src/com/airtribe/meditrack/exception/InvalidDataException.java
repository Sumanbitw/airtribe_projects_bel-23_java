package com.airtribe.meditrack.exception;

/**
 * Thrown when input or persisted data fails validation.
 * Supports exception chaining through the cause constructor.
 */
public class InvalidDataException extends Exception {

    public InvalidDataException(String message) {
        super(message);
    }

    public InvalidDataException(String message, Throwable cause) {
        super(message, cause);
    }
}
