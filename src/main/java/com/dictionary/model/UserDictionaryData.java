package com.dictionary.model;

import com.dictionary.validation.Validation;

import java.util.List;

/**
 * Snapshot of user-specific dictionary data persisted to disk.
 *
 * @param entries user-defined word entries
 * @param favorites list of favorite word keys
 * @param searchHistory list of recent search terms
 */
public record UserDictionaryData(
    List<WordEntry> entries,
    List<String> favorites,
    List<String> searchHistory
) {
    public UserDictionaryData {
        entries = entries == null ? List.of() : List.copyOf(entries);
        favorites = Validation.normalizeList(favorites);
        searchHistory = Validation.normalizeList(searchHistory);
    }

    /**
     * Creates an empty data snapshot with no entries, favorites, or history.
     *
     * @return an empty {@code UserDictionaryData} instance
     */
    public static UserDictionaryData empty() {
        return new UserDictionaryData(List.of(), List.of(), List.of());
    }
}
