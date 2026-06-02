package com.dictionary.exception;

/**
 * Raised when a requested word cannot be found.
 */
public class WordNotFoundException extends RuntimeException {
    /**
     * Creates an exception with a descriptive message.
     *
     * @param message details about the missing word
     */
    public WordNotFoundException(String message) {
        super(message);
    }
}
