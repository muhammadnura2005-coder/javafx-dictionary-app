# Lexora Dictionary

A premium offline desktop dictionary application built with JavaFX 26 and Java 26.

## Overview

Lexora is a full-featured offline dictionary that provides fast word lookups, rich metadata, favorites management, search history tracking, and persistent local data storage. All features work without an internet connection, ensuring complete privacy and instant access.

### Key Features

- **FR1: Browse Dictionary** - View all words alphabetically sorted (A-Z, case-insensitive)
- **FR2: Search Functionality** - Fast case-insensitive substring search with history tracking
- **FR3: Add Words** - Create custom dictionary entries with full metadata
- **FR4: Edit Words** - Modify user-added entries (base dictionary entries are read-only)
- **FR5: Delete Words** - Remove user-added entries with confirmation prompt
- **FR6: Persistent Storage** - Automatically saves entries to local JSON file
- **FR7: Auto-load** - Loads base dictionary + user entries on application startup
- **Favorites** - Mark words as favorites and filter list to show only favorites
- **Search History** - View recent searches and quick access to previous lookups
- **Light/Dark Mode** - Theme toggle for user preference
- **Responsive UI** - Full desktop application with responsive dialogs and layouts

## Prerequisites

- **Java Development Kit (JDK) 26** or later
  - Download from [oracle.com/java](https://www.oracle.com/java/technologies/downloads/#java26)
  - Verify installation: `java -version`

- **Gradle** (included via Gradle Wrapper)
  - The project uses Gradle 8.4+ via `gradlew` and `gradlew.bat`

- **JavaFX SDK 26**
  - Automatically downloaded via Gradle configuration
  - No separate installation required

## Quick Start

### Run the Application

Use the Gradle wrapper to run the application:

**Linux/macOS:**
```bash
./gradlew run
```

**Windows:**
```bash
gradlew.bat run
```

The application window opens after build completion.

### Build the Application

Create a JAR file for distribution:

```bash
./gradlew build
```

The JAR file is created in `build/libs/` directory. Run it with:
```bash
java -module-path /path/to/javafx-sdk/lib --add-modules javafx.controls -jar build/libs/app.jar
```

### Generate Javadoc

Create comprehensive API documentation:

```bash
./gradlew javadoc
```

Documentation is generated in `docs/` folder. Open `docs/index.html` in a browser to view the API reference.

## Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── com/dictionary/
│   │       ├── App.java                          # Main JavaFX UI class
│   │       ├── module-info.java                  # Java Module Descriptor
│   │       ├── model/
│   │       │   ├── WordEntry.java               # Word data record
│   │       │   └── UserDictionaryData.java      # User data snapshot
│   │       ├── service/
│   │       │   ├── DictionaryService.java       # Service interface
│   │       │   └── OfflineDictionaryService.java # Service implementation
│   │       ├── storage/
│   │       │   ├── BaseDictionaryRepository.java        # Interface for base dict
│   │       │   ├── ResourceDictionaryRepository.java    # Loads classpath resource
│   │       │   ├── UserDictionaryRepository.java        # Interface for user data
│   │       │   └── JsonUserDictionaryRepository.java    # Persistent local storage
│   │       ├── exception/
│   │       │   ├── DictionaryStorageException.java
│   │       │   ├── DuplicateWordException.java
│   │       │   ├── ReadOnlyEntryException.java
│   │       │   ├── ValidationException.java
│   │       │   └── WordNotFoundException.java
│   │       └── validation/
│   │           └── Validation.java               # Centralized validation utility
│   └── resources/
│       ├── data/
│       │   └── base-dictionary.json             # 13 seed words
│       └── styles/
│           └── app.css                           # Light/dark theme styles
│
build.gradle                                       # Gradle build configuration
gradlew / gradlew.bat                             # Gradle wrapper scripts
README.md                                         # This file
```

## Architecture

The application follows a **3-Layer Clean Architecture** pattern:

### 1. **Model Layer** (`model/`)
- `WordEntry`: Immutable record representing a word with metadata (word, meaning, synonyms, antonyms, examples, part of speech, pronunciation, difficulty)
- `UserDictionaryData`: Immutable snapshot of user data (entries list, favorites, search history)

### 2. **Service Layer** (`service/`)
- `DictionaryService`: Contract defining all dictionary operations (CRUD, favorites, search history)
- `OfflineDictionaryService`: Implementation that merges base dictionary with user data, handles persistence

### 3. **Storage Layer** (`storage/`)
- `BaseDictionaryRepository`: Interface for reading immutable base dictionary
- `ResourceDictionaryRepository`: Loads base dictionary from classpath `/data/base-dictionary.json`
- `UserDictionaryRepository`: Interface for user data persistence
- `JsonUserDictionaryRepository`: Implements local JSON file storage at `~/.dictionary-app/user-data.json`

### UI Layer (`App.java`)
- Monolithic JavaFX Application class managing all UI components, event handling, and integration with service layer

## Data Persistence

### Locations

- **Base Dictionary**: Embedded in JAR at `classpath:/data/base-dictionary.json` (read-only)
- **User Data**: `~/.dictionary-app/user-data.json` (created automatically if missing)

### Format

User data is stored as JSON:
```json
{
  "entries": [
    {
      "word": "example",
      "meaning": "a thing characteristic of its kind or illustrating a general rule",
      "synonyms": ["instance", "specimen"],
      "antonyms": [],
      "examples": ["This is an example of JSON format"],
      "partOfSpeech": "noun",
      "pronunciation": "IG-ZAM-pul",
      "difficulty": "Beginner"
    }
  ],
  "favorites": ["example"],
  "searchHistory": ["example", "word"]
}
```

## Validation Rules

Words are validated according to the following constraints:

| Field | Constraints |
|-------|------------|
| **Word** | Required, max 50 characters, must be unique in dictionary |
| **Meaning** | Required, max 500 characters |
| **Part of Speech** | Optional, max 50 characters |
| **Pronunciation** | Optional, max 100 characters |
| **Difficulty** | Optional, must be one of: Beginner, Intermediate, Advanced |
| **Synonyms** | Optional, list of strings (max 10 items, 50 chars each) |
| **Antonyms** | Optional, list of strings (max 10 items, 50 chars each) |
| **Examples** | Optional, list of strings (max 5 items, 200 chars each) |

**Base Dictionary Protection**: Entries from the base dictionary cannot be deleted or modified. Adding a duplicate word to user entries raises `DuplicateWordException`.

## Development

### Build from Source

```bash
./gradlew clean build
```

### Run Tests

```bash
./gradlew test
```

### Code Style & Documentation

All public APIs include comprehensive Javadoc documentation:
- **Classes**: Overview, architecture, key responsibilities
- **Methods**: Purpose, parameters, return values, exceptions
- **Records**: Field descriptions and canonical/convenience constructors

### IDE Setup

Recommended: IntelliJ IDEA or Eclipse with Gradle and JavaFX plugins

**VS Code Setup**:
1. Install "Extension Pack for Java" (Microsoft)
2. Install "JavaFX Support" extension
3. Configure JDK 26 in VS Code settings

## Troubleshooting

### Module System Errors
If you see module-related errors, ensure `module-info.java` is present and JDK 26 is in use:
```bash
java -version
```

### Storage Errors
If you see storage warnings on startup:
- Check that `~/.dictionary-app/` directory has read/write permissions
- On Windows, this is `%USERPROFILE%\.dictionary-app\`

### JavaFX Runtime Errors
If dialogs don't appear or UI is broken:
- Verify JavaFX 26 SDK is installed
- Run `./gradlew clean build` to refresh dependencies

## License

This project is provided as-is for educational and personal use.

## Support

For issues, feature requests, or feedback, refer to the PRD (Product Requirements Document) or review the application's help information within the UI.

---

**Version**: 1.0  
**Last Updated**: June 2, 2026  
**Built With**: Java 26, JavaFX 26, Gradle 8.4
