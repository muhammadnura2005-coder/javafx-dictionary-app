package com.dictionary.storage;

import com.dictionary.exception.DictionaryStorageException;
import com.dictionary.model.UserDictionaryData;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * JSON-backed repository for user dictionary data.
 */
public class JsonUserDictionaryRepository implements UserDictionaryRepository {
    private final Path dataPath;
    private final ObjectMapper mapper = new ObjectMapper();
    private String lastErrorMessage;

    /**
     * Creates a repository bound to the given JSON path.
     *
     * @param dataPath path to the user data JSON file
     */
    public JsonUserDictionaryRepository(Path dataPath) {
        this.dataPath = dataPath;
    }

    @Override
    /**
     * Loads user data from disk, returning an empty snapshot on failure.
     *
     * @return stored user data or an empty snapshot
     */
    public UserDictionaryData load() {
        lastErrorMessage = null;
        try {
            ensureFileExists();
            try (InputStream stream = Files.newInputStream(dataPath)) {
                UserDictionaryData data = mapper.readValue(stream, UserDictionaryData.class);
                return data == null ? UserDictionaryData.empty() : data;
            }
        } catch (IOException | RuntimeException ex) {
            lastErrorMessage = "Failed to load user dictionary data. Starting with an empty dictionary.";
            return UserDictionaryData.empty();
        }
    }

    @Override
    /**
     * Saves user data to disk.
     *
     * @param data snapshot to persist
     * @throws DictionaryStorageException if writing fails
     */
    public void save(UserDictionaryData data) {
        ensureDirectory();
        try {
            mapper.writerWithDefaultPrettyPrinter().writeValue(dataPath.toFile(), data);
        } catch (IOException ex) {
            throw new DictionaryStorageException("Failed to save user dictionary data.", ex);
        }
    }

    /**
     * Returns the last load error message, if any.
     *
     * @return error message or {@code null} when no load error occurred
     */
    public String getLastErrorMessage() {
        return lastErrorMessage;
    }

    private void ensureFileExists() {
        if (Files.exists(dataPath)) {
            return;
        }
        ensureDirectory();
        try {
            mapper.writerWithDefaultPrettyPrinter().writeValue(dataPath.toFile(), UserDictionaryData.empty());
        } catch (IOException ex) {
            throw new DictionaryStorageException("Failed to initialize user data file.", ex);
        }
    }

    private void ensureDirectory() {
        try {
            Path parent = dataPath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
        } catch (IOException ex) {
            throw new DictionaryStorageException("Failed to create data directory.", ex);
        }
    }
}
