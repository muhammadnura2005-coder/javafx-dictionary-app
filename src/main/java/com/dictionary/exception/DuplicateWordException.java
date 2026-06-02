package com.dictionary.exception;

/**
 * Raised when attempting to add a word that already exists.
 */
public class DuplicateWordException extends RuntimeException {
    /**
     * Creates an exception with a descriptive message.
     *
     * @param message details about the duplicate word
     */
    public DuplicateWordException(String message) {
        super(message);
    }
}
