package com.dictionary.exception;

/**
 * Raised when user input fails validation rules.
 */
public class ValidationException extends RuntimeException {
    /**
     * Creates an exception with a descriptive message.
     *
     * @param message validation failure details
     */
    public ValidationException(String message) {
        super(message);
    }
}
