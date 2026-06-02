# JavaFX Dictionary App PRD

Version: 0.1
Date: 2026-05-31
Owner: Student Team

## 1. Overview
A small, modular JavaFX desktop dictionary that lets users store, search, edit, and remove word meanings. The app persists data locally and includes full Javadoc for all public APIs.

## 2. Goals
- Build a JavaFX GUI application.
- Use a modular architecture with clear method specifications.
- Apply exception handling and assertions where appropriate.
- Generate Javadoc for all public classes and methods.
- Push source code and generated Javadoc to GitHub.

## 3. Non-Goals
- User accounts, cloud sync, or networking.
- Online dictionary API integration.
- Advanced linguistics features (synonyms, pronunciations, etc.).

## 4. Target Users
- Students and instructors evaluating a basic JavaFX dictionary project.

## 5. Tech Stack
- JDK 26
- JavaFX SDK 26
- Gradle build tool
- Java modules enabled (module-info.java)
- Local JSON storage

## 6. Prerequisites / Resources to Install
- JDK 26
- JavaFX SDK 26
- Gradle
- Git
- VS Code + Java Extension Pack
- Scene Builder (optional, for UI layout)
- GitHub account

## 7. Core Features (v1)
- List all words (A-Z sorted).
- Search words by partial match (case-insensitive).
- Add a new word with meaning.
- Edit meaning for an existing word.
- Delete a word with confirmation.
- Persist data locally and restore on app restart.

## 8. Functional Requirements
- FR1: The app shall display all words in a list sorted A-Z.
- FR2: The app shall filter the word list by a case-insensitive search query.
- FR3: The app shall allow adding a new word with meaning.
- FR4: The app shall allow editing the meaning of an existing word.
- FR5: The app shall allow deleting a word after confirmation.
- FR6: The app shall persist changes to a local JSON file automatically.
- FR7: The app shall load existing words on startup.

## 9. Data Rules and Validation
- Word must be unique (case-insensitive).
- Word and meaning must be non-empty and trimmed.
- Max word length: 50 characters.
- Max meaning length: 500 characters.

## 10. Seed Data
- Ship with a small starter list (10-20 entries) stored in the JSON file.

## 11. Method Specifications (Service Layer)
- addWord(word, meaning)
  - Preconditions: word and meaning are non-empty; word is unique (case-insensitive).
  - Postconditions: word entry exists in storage.
  - Errors: DuplicateWordException, ValidationException.

- updateWord(word, newMeaning)
  - Preconditions: word exists; newMeaning is non-empty.
  - Postconditions: meaning is updated.
  - Errors: WordNotFoundException, ValidationException.

- removeWord(word)
  - Preconditions: word exists.
  - Postconditions: word entry removed.
  - Errors: WordNotFoundException.

- getMeaning(word)
  - Preconditions: word exists.
  - Postconditions: meaning returned.
  - Errors: WordNotFoundException.

- listWords()
  - Returns: all words sorted A-Z.

- search(query)
  - Returns: entries where word contains query (case-insensitive).

- load()
  - Reads the JSON file; on error, provide a user-friendly message and keep app usable.

- save()
  - Writes the JSON file; on error, provide a user-friendly message.

## 12. UI/UX Requirements
- Clean minimal light theme with strong spacing and typography.
- Two-panel layout: list on left, details on right.
- Clear input labels and primary actions.
- Inline error feedback for invalid input.
- Confirmation dialog for delete action.
- Keyboard-friendly navigation (tab order, Enter to submit).

## 13. Architecture and Modularity
- Model: WordEntry
- Service: DictionaryService (business rules + validation)
- Storage: JsonDictionaryRepository
- UI: JavaFX views/controllers
- Utilities: validation helpers, constants, and error mapping

## 14. Exception Handling and Assertions
- Use custom exceptions for user-visible validation and domain errors.
- Use assertions for internal invariants (example: storage map not null).

## 15. Documentation
- Javadoc for all public classes and methods.
- Include preconditions, postconditions, and error cases in method docs.
- Generated Javadoc stored in docs/ at repo root.

## 16. Deliverables
- Source code in GitHub repository.
- Generated Javadoc in docs/ folder.
- Short README with run instructions.

## 17. Success Criteria
- All core features work end-to-end.
- Data persists across restarts.
- Javadoc builds without errors and covers all public APIs.
- Repository contains both source and documentation.

## 18. Risks and Mitigations
- Risk: JavaFX setup issues on Windows.
  - Mitigation: Provide clear Gradle configuration and module settings.
- Risk: JSON parse errors on corrupted file.
  - Mitigation: Fail safely with user message and offer reset.

## 19. Out of Scope
- Online dictionary API integration.
- User authentication or cloud sync.
- Advanced analytics or ML features.
