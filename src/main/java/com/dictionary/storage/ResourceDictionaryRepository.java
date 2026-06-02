package com.dictionary.storage;

import com.dictionary.model.WordEntry;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/**
 * Loads the base dictionary dataset from a classpath resource.
 */
public class ResourceDictionaryRepository implements BaseDictionaryRepository {
    private final ObjectMapper mapper = new ObjectMapper();
    private final String resourcePath;
    private String lastErrorMessage;

    /**
     * Creates a repository that reads from the given resource path.
     *
     * @param resourcePath classpath location of the base dictionary JSON
     */
    public ResourceDictionaryRepository(String resourcePath) {
        this.resourcePath = resourcePath;
    }

    @Override
    /**
     * Loads the base dataset, returning an empty list on failure.
     *
     * @return list of base dictionary entries
     */
    public List<WordEntry> loadBase() {
        lastErrorMessage = null;
        try (InputStream stream = ResourceDictionaryRepository.class.getResourceAsStream(resourcePath)) {
            if (stream == null) {
                lastErrorMessage = "Base dictionary data is missing. The app will start with an empty list.";
                return List.of();
            }
            List<WordEntry> entries = mapper.readValue(stream, new TypeReference<List<WordEntry>>() {
            });
            return entries == null ? List.of() : entries;
        } catch (IOException ex) {
            lastErrorMessage = "Failed to load base dictionary data. The app will start with an empty list.";
            return List.of();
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
}
