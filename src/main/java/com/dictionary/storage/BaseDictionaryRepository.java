package com.dictionary.storage;

import com.dictionary.model.WordEntry;

import java.util.List;

/**
 * Provides read-only access to the built-in dictionary dataset.
 */
public interface BaseDictionaryRepository {
    /**
     * Loads the base dictionary entries.
     *
     * @return list of built-in entries
     */
    List<WordEntry> loadBase();
}
