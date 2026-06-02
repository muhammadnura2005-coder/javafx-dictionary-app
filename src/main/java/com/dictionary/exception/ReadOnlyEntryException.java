package com.dictionary.exception;

/**
 * Raised when a user attempts to modify a read-only entry.
 */
public class ReadOnlyEntryException extends RuntimeException {
    /**
     * Creates an exception with a descriptive message.
     *
     * @param message details about the read-only restriction
     */
    public ReadOnlyEntryException(String message) {
        super(message);
    }
}
