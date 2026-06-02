package com.dictionary.model;

import com.dictionary.validation.Validation;

import java.util.List;

/**
 * Immutable word entry with optional metadata and validation rules.
 *
 * @param word primary word text (required, max 50 chars)
 * @param meaning definition text (required, max 500 chars)
 * @param synonyms list of synonym strings
 * @param antonyms list of antonym strings
 * @param examples list of usage examples
 * @param partOfSpeech part of speech label
 * @param pronunciation pronunciation hint
 * @param difficulty difficulty label (Beginner, Intermediate, Advanced, or blank)
 */
public record WordEntry(
    String word,
    String meaning,
    List<String> synonyms,
    List<String> antonyms,
    List<String> examples,
    String partOfSpeech,
    String pronunciation,
    String difficulty
) {
    public WordEntry {
        word = Validation.normalizeWord(word);
        meaning = Validation.normalizeMeaning(meaning);
        synonyms = Validation.normalizeList(synonyms);
        antonyms = Validation.normalizeList(antonyms);
        examples = Validation.normalizeList(examples);
        partOfSpeech = Validation.normalizeText(partOfSpeech);
        pronunciation = Validation.normalizeText(pronunciation);
        difficulty = Validation.normalizeText(difficulty);

        Validation.requireNonBlank(word, "Word");
        Validation.requireNonBlank(meaning, "Meaning");
        Validation.requireMaxLength(word, 50, "Word");
        Validation.requireMaxLength(meaning, 500, "Meaning");
        Validation.requireAllowed(difficulty, Validation.DIFFICULTY_LEVELS, "Difficulty");
    }

    /**
     * Creates a minimal entry with empty metadata fields.
     *
     * @param word word text (required)
     * @param meaning definition text (required)
     */
    public WordEntry(String word, String meaning) {
        this(word, meaning, List.of(), List.of(), List.of(), "", "", "");
    }
}
