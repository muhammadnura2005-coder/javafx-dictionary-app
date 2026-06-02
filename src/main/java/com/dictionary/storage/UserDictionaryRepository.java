package com.dictionary.storage;

import com.dictionary.model.UserDictionaryData;

/**
 * Persists user dictionary data (entries, favorites, and search history).
 */
public interface UserDictionaryRepository {
    /**
     * Loads the user dictionary data snapshot.
     *
     * @return stored user data, or an empty snapshot if none exists
     */
    UserDictionaryData load();

    /**
     * Saves the user dictionary data snapshot.
     *
     * @param data data to persist
     */
    void save(UserDictionaryData data);
}
