package com.dictionary.service;

import com.dictionary.exception.DuplicateWordException;
import com.dictionary.exception.ReadOnlyEntryException;
import com.dictionary.exception.ValidationException;
import com.dictionary.exception.WordNotFoundException;
import com.dictionary.model.WordEntry;

import java.util.List;
import java.util.Optional;

/**
 * Core dictionary operations for managing words, favorites, and search history.
 */
public interface DictionaryService {
    /**
     * Returns all available words sorted A-Z (case-insensitive).
     *
     * @return list of all word entries
     */
    List<WordEntry> listWords();

    /**
     * Searches for words that contain the given query (case-insensitive).
     *
     * @param query search text, may be blank
     * @return matching entries, or all entries when query is blank
     */
    List<WordEntry> search(String query);

    /**
     * Adds a new word entry to the user dictionary.
     *
     * @param entry new entry to add
     * @throws DuplicateWordException if the word already exists
     * @throws ValidationException if the entry fails validation rules
     */
    void addEntry(WordEntry entry);

    /**
     * Updates an existing word entry.
     *
     * @param entry updated entry contents
     * @throws WordNotFoundException if the word does not exist
     * @throws ValidationException if the entry fails validation rules
     */
    void updateEntry(WordEntry entry);

    /**
     * Removes a word from the user dictionary.
     *
     * @param word word to remove
     * @throws ReadOnlyEntryException if the word is read-only
     * @throws WordNotFoundException if the word does not exist
     */
    void removeWord(String word);

    /**
     * Returns a word entry, throwing if it does not exist.
     *
     * @param word lookup key
     * @return the matching word entry
     * @throws WordNotFoundException if the word does not exist
     */
    WordEntry getEntry(String word);

    /**
     * Attempts to find a word entry without throwing exceptions.
     *
     * @param word lookup key
     * @return an {@code Optional} with the entry when found
     */
    Optional<WordEntry> findEntry(String word);

    /**
     * Returns all favorited entries.
     *
     * @return list of favorited words
     */
    List<WordEntry> listFavorites();

    /**
     * Checks whether a word is marked as a favorite.
     *
     * @param word lookup key
     * @return {@code true} if the word is a favorite
     */
    boolean isFavorite(String word);

    /**
     * Marks a word as a favorite.
     *
     * @param word lookup key
     * @throws WordNotFoundException if the word does not exist
     */
    void addFavorite(String word);

    /**
     * Removes a word from favorites.
     *
     * @param word lookup key
     */
    void removeFavorite(String word);

    /**
     * Returns the recorded search history.
     *
     * @return list of search queries
     */
    List<String> getSearchHistory();

    /**
     * Records a search query for history tracking.
     *
     * @param query search text
     */
    void recordSearch(String query);
}
