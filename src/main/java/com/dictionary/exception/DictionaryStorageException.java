package com.dictionary.exception;

/**
 * Signals a storage-related failure when loading or saving dictionary data.
 */
public class DictionaryStorageException extends RuntimeException {
    /**
     * Creates a storage exception with a descriptive message.
     *
     * @param message user-facing description of the failure
     */
    public DictionaryStorageException(String message) {
        super(message);
    }

    /**
     * Creates a storage exception with a descriptive message and root cause.
     *
     * @param message user-facing description of the failure
     * @param cause underlying cause of the failure
     */
    public DictionaryStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
