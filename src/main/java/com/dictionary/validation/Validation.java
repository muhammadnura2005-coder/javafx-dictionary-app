package com.dictionary.validation;

import com.dictionary.exception.ValidationException;

/**
 * Centralized validation and normalization utility for dictionary data.
 * <p>
 * This utility class provides:
 * <ul>
 *   <li>Text normalization methods (trim, filter nulls)</li>
 *   <li>Input validation methods (require non-blank, max length, allowed values)</li>
 *   <li>Predefined difficulty level set</li>
 * </ul>
 * </p>
 * <p>
 * All methods are static and utility-based. Cannot be instantiated.
 * </p>
 */
public final class Validation {
    /**
     * The set of valid difficulty levels for words.
     */
    public static final java.util.Set<String> DIFFICULTY_LEVELS = java.util.Set.of(
            "Beginner",
            "Intermediate",
            "Advanced"
    );

    private Validation() {
    }

    /**
     * Normalizes a word string by trimming whitespace.
     * <p>
     * Converts null to empty string, otherwise trims leading/trailing whitespace.
     * </p>
     *
     * @param word The word string to normalize (may be null)
     * @return Trimmed word or empty string if input was null
     */
    public static String normalizeWord(String word) {
        return word == null ? "" : word.trim();
    }

    /**
     * Normalizes a meaning/definition string by trimming whitespace.
     * <p>
     * Converts null to empty string, otherwise trims leading/trailing whitespace.
     * </p>
     *
     * @param meaning The meaning string to normalize (may be null)
     * @return Trimmed meaning or empty string if input was null
     */
    public static String normalizeMeaning(String meaning) {
        return meaning == null ? "" : meaning.trim();
    }

    /**
     * Normalizes an optional string field by trimming whitespace.
     * <p>
     * Converts null to empty string, otherwise trims leading/trailing whitespace.
     * Used for non-required metadata fields like part of speech, pronunciation, etc.
     * </p>
     *
     * @param value The optional value to normalize (may be null)
     * @return Trimmed value or empty string if input was null
     */
    public static String normalizeOptional(String value) {
        return value == null ? "" : value.trim();
    }

    /**
     * Normalizes a generic text string by trimming whitespace.
     * <p>
     * Alias for normalizeOptional() for semantic clarity when normalizing generic text.
     * </p>
     *
     * @param value The text value to normalize (may be null)
     * @return Trimmed value or empty string if input was null
     */
    public static String normalizeText(String value) {
        return normalizeOptional(value);
    }

    /**
     * Normalizes a list by trimming each element and filtering nulls/empties.
     * <p>
     * Returns an immutable defensive copy where all elements are trimmed and non-empty.
     * Null or empty input lists return an empty list.
     * </p>
     *
     * @param values The list to normalize (may be null or empty)
     * @return Immutable list of trimmed non-empty strings (may be empty)
     */
    public static java.util.List<String> normalizeList(java.util.List<String> values) {
        if (values == null || values.isEmpty()) {
            return java.util.List.of();
        }
        java.util.List<String> cleaned = new java.util.ArrayList<>();
        for (String value : values) {
            if (value == null) {
                continue;
            }
            String trimmed = value.trim();
            if (!trimmed.isEmpty()) {
                cleaned.add(trimmed);
            }
        }
        return java.util.List.copyOf(cleaned);
    }

    /**
     * Validates that a required field is non-blank.
     * <p>
     * Throws ValidationException if the value is null or contains only whitespace.
     * </p>
     *
     * @param value The value to validate (must not be null or blank)
     * @param fieldName The name of the field (used in error message)
     * @throws ValidationException If value is null or blank
     */
    public static void requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " is required.");
        }
    }

    /**
     * Validates that a field does not exceed a maximum length.
     * <p>
     * Throws ValidationException if the value length exceeds the maximum.
     * Null values are allowed (treated as empty).
     * </p>
     *
     * @param value The value to validate (may be null)
     * @param max The maximum allowed length
     * @param fieldName The name of the field (used in error message)
     * @throws ValidationException If value exceeds maximum length
     */
    public static void requireMaxLength(String value, int max, String fieldName) {
        if (value != null && value.length() > max) {
            throw new ValidationException(fieldName + " must be at most " + max + " characters.");
        }
    }

    /**
     * Validates that a field value is in the allowed set.
     * <p>
     * Throws ValidationException if the value is not in the allowed set.
     * Null or blank values are allowed (treated as optional).
     * </p>
     *
     * @param value The value to validate (may be null or blank for optional fields)
     * @param allowed The set of allowed values
     * @param fieldName The name of the field (used in error message)
     * @throws ValidationException If non-blank value is not in allowed set
     */
    public static void requireAllowed(String value, java.util.Set<String> allowed, String fieldName) {
        if (value == null || value.isBlank()) {
            return;
        }
        if (!allowed.contains(value)) {
            throw new ValidationException(fieldName + " must be one of: " + allowed + ".");
        }
    }
}
