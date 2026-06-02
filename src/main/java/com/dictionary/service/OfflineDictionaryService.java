package com.dictionary.service;

import com.dictionary.exception.DuplicateWordException;
import com.dictionary.exception.ReadOnlyEntryException;
import com.dictionary.exception.WordNotFoundException;
import com.dictionary.model.UserDictionaryData;
import com.dictionary.model.WordEntry;
import com.dictionary.storage.BaseDictionaryRepository;
import com.dictionary.storage.UserDictionaryRepository;
import com.dictionary.validation.Validation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Offline implementation that merges a base dictionary with user data.
 */
public class OfflineDictionaryService implements DictionaryService {
    private final BaseDictionaryRepository baseRepository;
    private final UserDictionaryRepository userRepository;

    private final Map<String, WordEntry> baseEntries = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
    private final Map<String, WordEntry> userEntries = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
    private final Set<String> favorites = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
    private final List<String> searchHistory = new ArrayList<>();

    private final Map<String, WordEntry> mergedCache = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
    private boolean mergedDirty = true;

    /**
     * Creates a service backed by the given repositories.
     *
     * @param baseRepository repository for read-only base entries
     * @param userRepository repository for user-managed entries
     */
    public OfflineDictionaryService(BaseDictionaryRepository baseRepository, UserDictionaryRepository userRepository) {
        this.baseRepository = baseRepository;
        this.userRepository = userRepository;
        loadBaseEntries();
        loadUserData();
        assert baseEntries != null : "baseEntries map must not be null";
    }

    /** {@inheritDoc} */
    @Override
    public List<WordEntry> listWords() {
        return new ArrayList<>(getMergedEntries().values());
    }

    /** {@inheritDoc} */
    @Override
    public List<WordEntry> search(String query) {
        String normalized = query == null ? "" : query.trim().toLowerCase();
        if (normalized.isEmpty()) {
            return listWords();
        }

        List<WordEntry> results = new ArrayList<>();
        for (WordEntry entry : getMergedEntries().values()) {
            if (entry.word().toLowerCase().contains(normalized)) {
                results.add(entry);
            }
        }

        results.sort(Comparator.comparing(WordEntry::word, String.CASE_INSENSITIVE_ORDER));
        return results;
    }

    /** {@inheritDoc} */
    @Override
    public void addEntry(WordEntry entry) {
        if (entry == null) {
            throw new IllegalArgumentException("Entry cannot be null.");
        }
        if (getMergedEntries().containsKey(entry.word())) {
            throw new DuplicateWordException("Word already exists: " + entry.word());
        }
        userEntries.put(entry.word(), entry);
        mergedDirty = true;
        persist();
    }

    /** {@inheritDoc} */
    @Override
    public void updateEntry(WordEntry entry) {
        if (entry == null) {
            throw new IllegalArgumentException("Entry cannot be null.");
        }
        String normalized = Validation.normalizeWord(entry.word());
        if (!getMergedEntries().containsKey(normalized)) {
            throw new WordNotFoundException("Word not found: " + normalized);
        }
        userEntries.put(normalized, entry);
        mergedDirty = true;
        persist();
    }

    /** {@inheritDoc} */
    @Override
    public void removeWord(String word) {
        String normalized = Validation.normalizeWord(word);
        if (userEntries.containsKey(normalized)) {
            userEntries.remove(normalized);
            mergedDirty = true;
            persist();
            return;
        }
        if (baseEntries.containsKey(normalized)) {
            throw new ReadOnlyEntryException("Built-in words cannot be deleted.");
        }
        throw new WordNotFoundException("Word not found: " + normalized);
    }

    /** {@inheritDoc} */
    @Override
    public WordEntry getEntry(String word) {
        WordEntry entry = getMergedEntries().get(Validation.normalizeWord(word));
        if (entry == null) {
            throw new WordNotFoundException("Word not found: " + word);
        }
        return entry;
    }

    /** {@inheritDoc} */
    @Override
    public Optional<WordEntry> findEntry(String word) {
        return Optional.ofNullable(getMergedEntries().get(Validation.normalizeWord(word)));
    }

    /** {@inheritDoc} */
    @Override
    public List<WordEntry> listFavorites() {
        List<WordEntry> results = new ArrayList<>();
        for (String favorite : favorites) {
            WordEntry entry = getMergedEntries().get(favorite);
            if (entry != null) {
                results.add(entry);
            }
        }
        results.sort(Comparator.comparing(WordEntry::word, String.CASE_INSENSITIVE_ORDER));
        return results;
    }

    /** {@inheritDoc} */
    @Override
    public boolean isFavorite(String word) {
        String normalized = Validation.normalizeWord(word);
        return favorites.contains(normalized);
    }

    /** {@inheritDoc} */
    @Override
    public void addFavorite(String word) {
        String normalized = Validation.normalizeWord(word);
        if (!getMergedEntries().containsKey(normalized)) {
            throw new WordNotFoundException("Word not found: " + normalized);
        }
        favorites.add(normalized);
        persist();
    }

    /** {@inheritDoc} */
    @Override
    public void removeFavorite(String word) {
        String normalized = Validation.normalizeWord(word);
        favorites.remove(normalized);
        persist();
    }

    /** {@inheritDoc} */
    @Override
    public List<String> getSearchHistory() {
        return List.copyOf(searchHistory);
    }

    /** {@inheritDoc} */
    @Override
    public void recordSearch(String query) {
        String normalized = Validation.normalizeWord(query);
        if (normalized.isEmpty()) {
            return;
        }
        searchHistory.add(normalized);
        persist();
    }

    private Map<String, WordEntry> getMergedEntries() {
        if (!mergedDirty) {
            return mergedCache;
        }
        mergedCache.clear();
        mergedCache.putAll(baseEntries);
        mergedCache.putAll(userEntries);
        mergedDirty = false;
        return mergedCache;
    }

    private void loadBaseEntries() {
        for (WordEntry entry : baseRepository.loadBase()) {
            baseEntries.put(entry.word(), entry);
        }
        mergedDirty = true;
    }

    private void loadUserData() {
        UserDictionaryData data = userRepository.load();
        userEntries.clear();
        for (WordEntry entry : data.entries()) {
            userEntries.put(entry.word(), entry);
        }
        favorites.clear();
        for (String favorite : data.favorites()) {
            favorites.add(Validation.normalizeWord(favorite));
        }
        searchHistory.clear();
        searchHistory.addAll(data.searchHistory());
        mergedDirty = true;
    }

    private void persist() {
        UserDictionaryData data = new UserDictionaryData(
                new ArrayList<>(userEntries.values()),
                new ArrayList<>(favorites),
                new ArrayList<>(searchHistory)
        );
        userRepository.save(data);
    }
}
