package com.dictionary;

import com.dictionary.exception.ReadOnlyEntryException;
import com.dictionary.model.WordEntry;
import com.dictionary.service.DictionaryService;
import com.dictionary.service.OfflineDictionaryService;
import com.dictionary.storage.JsonUserDictionaryRepository;
import com.dictionary.storage.ResourceDictionaryRepository;
import com.dictionary.validation.Validation;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.control.ScrollPane;
import javafx.stage.Stage;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Main JavaFX application class for the Lexora Dictionary application.
 * <p>
 * This class serves as the entry point for the desktop dictionary UI, providing:
 * <ul>
 *   <li>Word list browsing (A-Z sorted, case-insensitive)</li>
 *   <li>Search functionality with history tracking</li>
 *   <li>Add, edit, and delete word operations</li>
 *   <li>Favorites management and filtering</li>
 *   <li>Light/dark theme toggle</li>
 *   <li>Persistent local storage of user data</li>
 * </ul>
 * </p>
 * <p>
 * Architecture: The application follows a 3-layer clean architecture pattern with
 * UI (this class), Service layer (DictionaryService), and Storage layer (repositories).
 * </p>
 */
public class App extends Application {
    private DictionaryService service;
    private final ObservableList<WordEntry> listItems = FXCollections.observableArrayList();
    private final ObservableList<String> recentItems = FXCollections.observableArrayList();

    private BorderPane root;
    private TextField searchField;
    private ListView<WordEntry> wordList;
    private ListView<String> recentList;
    private Label countLabel;
    private Label selectedWord;
    private Label partOfSpeechLabel;
    private Label pronunciationLabel;
    private Label difficultyChip;
    private Label statusLabel;
    private TextArea meaningArea;
    private FlowPane synonymPane;
    private FlowPane antonymPane;
    private VBox exampleBox;
    private Button favoriteButton;
    private Button favoritesToggle;
    private Button themeToggle;

    private WordEntry currentEntry;
    private boolean showFavoritesOnly = false;
    private boolean darkMode = false;

    /**
     * Initializes and displays the primary dictionary application window.
     * <p>
     * On startup:
     * <ol>
     *   <li>Loads the immutable base dictionary from classpath resource /data/base-dictionary.json</li>
     *   <li>Loads user-added entries from ~/.dictionary-app/user-data.json (creates if missing)</li>
     *   <li>Builds UI layout (header, word list, detail card) with search and toolbar controls</li>
     *   <li>Displays any storage load errors as startup warnings</li>
     *   <li>Shows empty state message until words are displayed</li>
     * </ol>
     * </p>
     *
     * @param stage The primary Stage provided by JavaFX Application.launch()
     */
    @Override
    public void start(Stage stage) {
        /**
         * Initialize repositories and service.
         */
        Path userDataPath = Paths.get(System.getProperty("user.home"), ".dictionary-app", "user-data.json");
        ResourceDictionaryRepository baseRepository = new ResourceDictionaryRepository("/data/base-dictionary.json");
        JsonUserDictionaryRepository userRepository = new JsonUserDictionaryRepository(userDataPath);
        service = new OfflineDictionaryService(baseRepository, userRepository);

        root = new BorderPane();
        root.getStyleClass().addAll("app-root", "theme-light");

        VBox header = buildHeader();
        VBox leftPane = buildWordListCard();
        VBox rightPane = buildDetailCard();

        root.setTop(header);
        root.setLeft(leftPane);
        root.setCenter(rightPane);

        BorderPane.setMargin(header, new Insets(20, 24, 12, 24));
        BorderPane.setMargin(leftPane, new Insets(0, 24, 24, 24));
        BorderPane.setMargin(rightPane, new Insets(0, 24, 24, 0));

        refreshList("");
        showEmptyState();
        updateRecentSearches();

        Scene scene = new Scene(root, 1100, 720);
        scene.getStylesheets().add(getClass().getResource("/styles/app.css").toExternalForm());
        stage.setTitle("Lexora Dictionary");
        stage.setScene(scene);
        stage.show();

        showStartupWarnings(baseRepository, userRepository);
    }

    /**
     * Builds the application header containing title, subtitle, search bar, and toolbar.
     * <p>
     * Layout structure:
     * <ul>
     *   <li>Brand title and subtitle</li>
     *   <li>Search field (live filtering) with Search/Clear buttons</li>
     *   <li>Dark mode theme toggle button</li>
     * </ul>
     * </p>
     *
     * @return A VBox containing the header layout with all controls
     */
    private VBox buildHeader() {
        Label title = new Label("Lexora Dictionary");
        title.getStyleClass().add("brand-title");

        Label subtitle = new Label("Premium offline dictionary with favorites, history, and fast search.");
        subtitle.getStyleClass().add("brand-subtitle");

        searchField = new TextField();
        searchField.setPromptText("Search any word...");
        searchField.getStyleClass().add("search-field");
        searchField.textProperty().addListener((obs, oldValue, newValue) -> refreshList(newValue));
        searchField.setOnAction(event -> performSearch());

        Button searchButton = new Button("Search");
        searchButton.getStyleClass().add("primary-button");
        searchButton.setOnAction(event -> performSearch());

        Button clearButton = new Button("Clear");
        clearButton.getStyleClass().add("ghost-button");
        clearButton.setOnAction(event -> clearSearch());

        themeToggle = new Button("Dark Mode");
        themeToggle.getStyleClass().add("outline-button");
        themeToggle.setOnAction(event -> toggleTheme());

        HBox searchRow = new HBox(10, searchField, searchButton, clearButton, themeToggle);
        searchRow.getStyleClass().add("search-row");
        searchRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        VBox header = new VBox(8, title, subtitle, searchRow);
        header.getStyleClass().add("header");
        return header;
    }

    /**
     * Builds the left-side word list panel with controls for browsing and management.
     * <p>
     * Features:
     * <ul>
     *   <li>Sorted A-Z word list (case-insensitive)</li>
     *   <li>Word count display</li>
     *   <li>Favorites filter toggle</li>
     *   <li>Search history view button</li>
     *   <li>Add new word button</li>
     * </ul>
     * </p>
     *
     * @return A VBox containing the word list and control buttons
     */
    private VBox buildWordListCard() {
        Label listTitle = new Label("My Dictionary");
        listTitle.getStyleClass().add("list-title");

        countLabel = new Label("0 words");
        countLabel.getStyleClass().add("count-chip");

        favoritesToggle = new Button("Show Favorites");
        favoritesToggle.getStyleClass().add("ghost-button");
        favoritesToggle.setOnAction(event -> toggleFavorites());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox listHeader = new HBox(8, listTitle, spacer, countLabel, favoritesToggle);
        listHeader.getStyleClass().add("list-header");
        listHeader.setAlignment(Pos.CENTER_LEFT);

        wordList = new ListView<>(listItems);
        wordList.getStyleClass().add("word-list");
        wordList.setPlaceholder(new Label("No words found."));
        wordList.setCellFactory(list -> new ListCell<>() {
            private final Label wordLabel = new Label();
            private final Label metaLabel = new Label();
            private final VBox container = new VBox(4, wordLabel, metaLabel);

            {
                wordLabel.getStyleClass().add("word-title");
                metaLabel.getStyleClass().add("word-snippet");
                getStyleClass().add("word-cell");
            }

            @Override
            protected void updateItem(WordEntry item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                wordLabel.setText(item.word());
                String meta = buildMeta(item);
                metaLabel.setText(meta);
                setGraphic(container);
            }
        });

        wordList.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue != null) {
                showEntry(newValue);
            }
        });

        Label recentTitle = new Label("Recent Searches");
        recentTitle.getStyleClass().add("section-title");

        recentList = new ListView<>(recentItems);
        recentList.getStyleClass().add("recent-list");
        recentList.setMaxHeight(140);
        recentList.setPlaceholder(new Label("No searches yet."));
        recentList.setOnMouseClicked(event -> {
            String selected = recentList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                searchField.setText(selected);
                performSearch();
            }
        });

        Button historyButton = new Button("View Full History");
        historyButton.getStyleClass().add("outline-button");
        historyButton.setOnAction(event -> showHistoryDialog());

        VBox card = new VBox(12, listHeader, wordList, recentTitle, recentList, historyButton);
        card.getStyleClass().addAll("card", "list-card");
        VBox.setVgrow(wordList, Priority.ALWAYS);
        return card;
    }

    private VBox buildDetailCard() {
        selectedWord = new Label("Search for a word");
        selectedWord.getStyleClass().add("detail-title");

        partOfSpeechLabel = new Label("");
        partOfSpeechLabel.getStyleClass().add("part-of-speech");

        pronunciationLabel = new Label("");
        pronunciationLabel.getStyleClass().add("pronunciation");

        difficultyChip = new Label("");
        difficultyChip.getStyleClass().add("difficulty-chip");

        HBox detailMeta = new HBox(8, partOfSpeechLabel, pronunciationLabel, difficultyChip);
        detailMeta.getStyleClass().add("meta-row");
        detailMeta.setAlignment(Pos.CENTER_LEFT);

        meaningArea = new TextArea();
        meaningArea.setWrapText(true);
        meaningArea.setEditable(false);
        meaningArea.getStyleClass().add("meaning-area");

        synonymPane = new FlowPane(8, 8);
        synonymPane.getStyleClass().add("chip-list");

        antonymPane = new FlowPane(8, 8);
        antonymPane.getStyleClass().add("chip-list");

        exampleBox = new VBox(6);
        exampleBox.getStyleClass().add("example-box");

        VBox synonymSection = buildSection("Synonyms", synonymPane);
        VBox antonymSection = buildSection("Antonyms", antonymPane);
        VBox exampleSection = buildSection("Examples", exampleBox);

        favoriteButton = new Button("Add to Favorites");
        favoriteButton.getStyleClass().add("outline-button");
        favoriteButton.setOnAction(event -> toggleFavorite());

        Button addButton = new Button("Add");
        Button editButton = new Button("Edit");
        Button deleteButton = new Button("Delete");

        addButton.getStyleClass().add("primary-button");
        editButton.getStyleClass().add("outline-button");
        deleteButton.getStyleClass().add("ghost-button");

        addButton.setOnAction(event -> showAddDialog());
        editButton.setOnAction(event -> showEditDialog());
        deleteButton.setOnAction(event -> deleteCurrentEntry());

        Region actionSpacer = new Region();
        HBox.setHgrow(actionSpacer, Priority.ALWAYS);

        HBox actionRow = new HBox(10, addButton, editButton, deleteButton, actionSpacer, favoriteButton);
        actionRow.getStyleClass().add("action-row");
        actionRow.setAlignment(Pos.CENTER_LEFT);

        statusLabel = new Label("");
        statusLabel.getStyleClass().add("status-text");

        VBox card = new VBox(12, selectedWord, detailMeta, meaningArea, synonymSection, antonymSection,
                exampleSection, statusLabel, actionRow);
        card.getStyleClass().addAll("card", "detail-card");
        VBox.setVgrow(meaningArea, Priority.ALWAYS);
        return card;
    }

    private VBox buildSection(String title, VBox content) {
        Label label = new Label(title);
        label.getStyleClass().add("section-title");
        return new VBox(6, label, content);
    }

    private VBox buildSection(String title, FlowPane content) {
        Label label = new Label(title);
        label.getStyleClass().add("section-title");
        return new VBox(6, label, content);
    }

    /**
     * Displays startup warnings if storage repositories encountered errors during initialization.
     * <p>
     * Called after repositories are loaded to alert user of issues such as:
     * <ul>
     *   <li>Base dictionary resource not found</li>
     *   <li>User data file corruption or read errors</li>
     *   <li>Permission issues</li>
     * </ul>
     * </p>
     *
     * @param baseRepository The base dictionary repository (immutable)
     * @param userRepository The user dictionary repository (persistent)
     */
    private void showStartupWarnings(ResourceDictionaryRepository baseRepository,
                                     JsonUserDictionaryRepository userRepository) {
        List<String> messages = new ArrayList<>();
        String baseError = baseRepository.getLastErrorMessage();
        if (baseError != null && !baseError.isBlank()) {
            messages.add(baseError);
        }
        String userError = userRepository.getLastErrorMessage();
        if (userError != null && !userError.isBlank()) {
            messages.add(userError);
        }
        if (!messages.isEmpty()) {
            showError("Storage warning", String.join(System.lineSeparator(), messages));
        }
    }

    /**
     * Executes a dictionary search and records the query in search history.
     * <p>
     * Filters the word list based on the search query (case-insensitive substring match),
     * records the query if non-empty, updates the display, and shows appropriate messages
     * (empty state or not found).
     * </p>
     */
    private void performSearch() {
        String query = Validation.normalizeWord(searchField.getText());
        refreshList(query);
        if (query.isEmpty()) {
            showEmptyState();
            return;
        }
        try {
            service.recordSearch(query);
        } catch (RuntimeException ex) {
            showError("Search history", ex.getMessage());
        }
        updateRecentSearches();

        Optional<WordEntry> exact = service.findEntry(query);
        if (exact.isPresent()) {
            showEntry(exact.get());
        } else if (!listItems.isEmpty()) {
            showEntry(listItems.get(0));
        } else {
            showNotFound(query);
        }
    }

    /**
     * Refreshes the word list display based on search query and filter settings.
     * <p>
     * Resets the list view, applies search filter (case-insensitive), applies favorites filter if enabled,
     * sorts results, and updates the word count label.
     * </p>
     *
     * @param query The search query string (empty string shows all words)
     */
    private void refreshList(String query) {
        List<WordEntry> source = showFavoritesOnly ? service.listFavorites() : service.listWords();
        List<WordEntry> results = filterByQuery(source, query);
        listItems.setAll(results);
        String label = showFavoritesOnly ? "favorites" : "words";
        countLabel.setText(results.size() + " " + label);
    }

    private List<WordEntry> filterByQuery(List<WordEntry> source, String query) {
        String normalized = query == null ? "" : query.trim().toLowerCase();
        if (normalized.isEmpty()) {
            return source;
        }
        List<WordEntry> results = new ArrayList<>();
        for (WordEntry entry : source) {
            if (entry.word().toLowerCase().contains(normalized)) {
                results.add(entry);
            }
        }
        results.sort((a, b) -> String.CASE_INSENSITIVE_ORDER.compare(a.word(), b.word()));
        return results;
    }

    /**
     * Displays the full details of the selected word entry in the detail panel.
     * <p>
     * Updates all detail labels, meaning area, synonym chips, antonym tags, example box,
     * difficulty badge, and updates the favorite button state.
     * </p>
     *
     * @param entry The WordEntry to display (non-null)
     */
    private void showEntry(WordEntry entry) {
        currentEntry = entry;
        selectedWord.setText(entry.word());
        meaningArea.setText(entry.meaning());

        partOfSpeechLabel.setText(entry.partOfSpeech().isBlank() ? "" : entry.partOfSpeech());
        pronunciationLabel.setText(entry.pronunciation().isBlank() ? "" : entry.pronunciation());
        difficultyChip.setText(entry.difficulty().isBlank() ? "" : entry.difficulty());

        fillChips(synonymPane, entry.synonyms());
        fillChips(antonymPane, entry.antonyms());
        fillExamples(entry.examples());

        updateFavoriteButton();
        statusLabel.setText("Loaded entry.");
    }

    /**
     * Shows an empty state message in the detail panel.
     * <p>
     * Clears all detail fields and displays a prompt to select a word from the list.
     * </p>
     */
    private void showEmptyState() {
        currentEntry = null;
        selectedWord.setText("Search for a word");
        partOfSpeechLabel.setText("");
        pronunciationLabel.setText("");
        difficultyChip.setText("");
        meaningArea.clear();
        synonymPane.getChildren().clear();
        antonymPane.getChildren().clear();
        exampleBox.getChildren().clear();
        statusLabel.setText("Type a word to search.");
        updateFavoriteButton();
    }

    /**
     * Shows a "not found" message when search yields no results.
     * <p>
     * Clears detail fields and displays a message with the failed search query.
     * </p>
     *
     * @param query The search query that yielded no matches
     */
    private void showNotFound(String query) {
        currentEntry = null;
        selectedWord.setText(query);
        partOfSpeechLabel.setText("");
        pronunciationLabel.setText("");
        difficultyChip.setText("");
        meaningArea.setText("No matching words in the offline dataset.");
        synonymPane.getChildren().clear();
        antonymPane.getChildren().clear();
        exampleBox.getChildren().clear();
        statusLabel.setText("Try another word or add it manually.");
        updateFavoriteButton();
    }

    /**
     * Opens the Add Word dialog for creating a new user dictionary entry.
     * <p>
     * On success, adds the entry to the dictionary, persists changes, refreshes the list,
     * and displays a confirmation message.
     * </p>
     */
    private void showAddDialog() {
        Optional<WordEntry> entry = showEntryDialog("Add Word", null, true);
        entry.ifPresent(newEntry -> {
            try {
                service.addEntry(newEntry);
                refreshList(searchField.getText());
                selectEntry(newEntry.word());
                statusLabel.setText("New word added.");
            } catch (RuntimeException ex) {
                showError("Add failed", ex.getMessage());
            }
        });
    }

    /**
     * Opens the Edit Word dialog for modifying the currently selected word.
     * <p>
     * Pre-fills the dialog with current word data but locks the word field (read-only).
     * On success, updates the entry, persists changes, refreshes the list, and shows confirmation.
     * </p>
     */
    private void showEditDialog() {
        if (currentEntry == null) {
            showInfo("Edit", "Select a word to edit.");
            return;
        }
        Optional<WordEntry> entry = showEntryDialog("Edit Word", currentEntry, false);
        entry.ifPresent(updated -> {
            try {
                service.updateEntry(updated);
                refreshList(searchField.getText());
                selectEntry(updated.word());
                statusLabel.setText("Word updated.");
            } catch (RuntimeException ex) {
                showError("Update failed", ex.getMessage());
            }
        });
    }

    /**
     * Prompts for confirmation and deletes the currently selected word.
     * <p>
     * Shows a confirmation dialog. On confirmation, removes the entry from the dictionary,
     * persists changes, refreshes the list, clears detail view, and displays confirmation message.
     * Cannot delete entries from the base (immutable) dictionary.
     * </p>
     */
    private void deleteCurrentEntry() {
        if (currentEntry == null) {
            showInfo("Delete", "Select a word to delete.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete \"" + currentEntry.word() + "\" from your dictionary?",
                ButtonType.OK, ButtonType.CANCEL);
        confirm.setHeaderText(null);
        confirm.setTitle("Confirm Delete");
        ((Button) confirm.getDialogPane().lookupButton(ButtonType.OK)).setDefaultButton(true);
        ((Button) confirm.getDialogPane().lookupButton(ButtonType.CANCEL)).setCancelButton(true);

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                service.removeWord(currentEntry.word());
                refreshList(searchField.getText());
                showEmptyState();
                statusLabel.setText("Word deleted.");
            } catch (ReadOnlyEntryException ex) {
                showInfo("Cannot delete", ex.getMessage());
            } catch (RuntimeException ex) {
                showError("Delete failed", ex.getMessage());
            }
        }
    }

    /**
     * Toggles the favorite status of the currently selected word.
     * <p>
     * Adds word to favorites if not already present, or removes it if already favorited.
     * Updates the favorites button state and refreshes the word list if favorites filter is active.
     * </p>
     */
    private void toggleFavorite() {
        if (currentEntry == null) {
            showInfo("Favorites", "Select a word first.");
            return;
        }
        try {
            if (service.isFavorite(currentEntry.word())) {
                service.removeFavorite(currentEntry.word());
                statusLabel.setText("Removed from favorites.");
            } else {
                service.addFavorite(currentEntry.word());
                statusLabel.setText("Added to favorites.");
            }
            updateFavoriteButton();
            refreshList(searchField.getText());
        } catch (RuntimeException ex) {
            showError("Favorites", ex.getMessage());
        }
    }

    /**
     * Updates the favorite button appearance based on favorite status of current entry.
     * <p>
     * Sets button text and visual style (active or inactive class) to reflect whether
     * the current word is favorited.
     * </p>
     */
    private void updateFavoriteButton() {
        if (currentEntry == null) {
            favoriteButton.setText("Add to Favorites");
            favoriteButton.getStyleClass().remove("favorite-active");
            favoriteButton.setDisable(true);
            return;
        }
        favoriteButton.setDisable(false);
        boolean favorite = service.isFavorite(currentEntry.word());
        favoriteButton.setText(favorite ? "Favorited" : "Add to Favorites");
        if (favorite) {
            if (!favoriteButton.getStyleClass().contains("favorite-active")) {
                favoriteButton.getStyleClass().add("favorite-active");
            }
        } else {
            favoriteButton.getStyleClass().remove("favorite-active");
        }
    }

    /**
     * Opens a reusable Add/Edit word entry dialog.
     * <p>
     * Presents a form with all word metadata fields (meaning, part of speech, pronunciation,
     * difficulty level, synonyms, antonyms, examples). The word field can be locked (read-only)
     * for edit mode. On successful form submission, returns a new WordEntry object.
     * </p>
     *
     * @param title Dialog title (e.g., "Add Word" or "Edit Word")
     * @param initial The initial word entry data to pre-populate form fields (null for Add mode)
     * @param allowWordEdit Whether the word field is editable (true for Add, false for Edit)
     * @return Optional containing the new/modified WordEntry if OK was clicked, empty if cancelled
     */
    private Optional<WordEntry> showEntryDialog(String title, WordEntry initial, boolean allowWordEdit) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        ((Button) dialog.getDialogPane().lookupButton(ButtonType.OK)).setDefaultButton(true);
        ((Button) dialog.getDialogPane().lookupButton(ButtonType.CANCEL)).setCancelButton(true);

        TextField wordField = new TextField(initial == null ? "" : initial.word());
        wordField.setPromptText("Word");
        wordField.setDisable(!allowWordEdit);

        TextArea meaningField = new TextArea(initial == null ? "" : initial.meaning());
        meaningField.setPromptText("Meaning");
        meaningField.setWrapText(true);
        meaningField.setPrefRowCount(5);
        meaningField.setMinHeight(100);

        TextField partField = new TextField(initial == null ? "" : initial.partOfSpeech());
        partField.setPromptText("Noun, Verb, Adjective...");

        TextField pronunciationField = new TextField(initial == null ? "" : initial.pronunciation());
        pronunciationField.setPromptText("DIK-shuh-ner-ee");

        ChoiceBox<String> difficultyBox = new ChoiceBox<>();
        difficultyBox.getItems().addAll("", "Beginner", "Intermediate", "Advanced");
        difficultyBox.setValue(initial == null ? "" : initial.difficulty());

        TextField synonymsField = new TextField(initial == null ? "" : String.join(", ", initial.synonyms()));
        synonymsField.setPromptText("Comma-separated");

        TextField antonymsField = new TextField(initial == null ? "" : String.join(", ", initial.antonyms()));
        antonymsField.setPromptText("Comma-separated");

        TextArea examplesField = new TextArea(initial == null ? "" : String.join("\n", initial.examples()));
        examplesField.setPromptText("One per line");
        examplesField.setWrapText(true);
        examplesField.setPrefRowCount(4);
        examplesField.setMinHeight(80);

        VBox content = new VBox(10,
                new Label("Word"), wordField,
                new Label("Meaning"), meaningField,
                new Label("Part of Speech"), partField,
                new Label("Pronunciation"), pronunciationField,
                new Label("Difficulty"), difficultyBox,
                new Label("Synonyms"), synonymsField,
                new Label("Antonyms"), antonymsField,
                new Label("Examples"), examplesField
        );
        content.setPadding(new Insets(15));
        content.setStyle("-fx-border-color: transparent;");
        
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefWidth(550);
        scrollPane.setPrefHeight(600);
        scrollPane.setStyle("-fx-padding: 0; -fx-border-color: transparent;");
        
        dialog.getDialogPane().setContent(scrollPane);
        dialog.getDialogPane().setPrefWidth(580);
        dialog.getDialogPane().setPrefHeight(680);
        dialog.setResizable(true);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                WordEntry entry = new WordEntry(
                        wordField.getText(),
                        meaningField.getText(),
                        parseCommaList(synonymsField.getText()),
                        parseCommaList(antonymsField.getText()),
                        parseLines(examplesField.getText()),
                        partField.getText(),
                        pronunciationField.getText(),
                        difficultyBox.getValue()
                );
                return Optional.of(entry);
            } catch (RuntimeException ex) {
                showError("Validation failed", ex.getMessage());
            }
        }
        return Optional.empty();
    }

    /**
     * Displays the search history dialog showing recent searches in reverse chronological order.
     * <p>
     * Shows a list view populated with searches performed during the session.
     * </p>
     */
    private void showHistoryDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Search History");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.CLOSE);

        ListView<String> historyList = new ListView<>();
        List<String> history = new ArrayList<>(service.getSearchHistory());
        Collections.reverse(history);
        historyList.setItems(FXCollections.observableArrayList(history));

        dialog.getDialogPane().setContent(historyList);
        dialog.showAndWait();
    }

    /**
     * Updates the recent searches list shown in the toolbar with the latest searches (up to 8).
     * <p>
     * Retrieves search history from service, extracts the most recent 8 entries, reverses to show
     * newest first, and updates the recentItems observable list.
     * </p>
     */
    private void updateRecentSearches() {
        List<String> history = new ArrayList<>(service.getSearchHistory());
        int start = Math.max(0, history.size() - 8);
        List<String> recent = history.subList(start, history.size());
        Collections.reverse(recent);
        recentItems.setAll(recent);
    }

    /**
     * Selects and scrolls to a specific word in the word list.
     * <p>
     * Performs case-insensitive lookup in the current list items, selects the matching entry
     * in the ListView, and auto-scrolls to make it visible.
     * </p>
     *
     * @param word The word to select (case-insensitive match)
     */
    private void selectEntry(String word) {
        for (WordEntry entry : listItems) {
            if (entry.word().equalsIgnoreCase(word)) {
                wordList.getSelectionModel().select(entry);
                wordList.scrollTo(entry);
                return;
            }
        }
    }

    private void fillChips(FlowPane pane, List<String> items) {
        pane.getChildren().clear();
        if (items == null || items.isEmpty()) {
            pane.getChildren().add(buildChip("None"));
            return;
        }
        for (String item : items) {
            pane.getChildren().add(buildChip(item));
        }
    }

    /**
     * Creates a styled chip (label) control for displaying tags like synonyms and antonyms.
     * <p>
     * Builds a Label with the "chip" CSS class for styling as a badge or tag.
     * </p>
     *
     * @param text The chip text content
     * @return A styled Label chip control
     */
    private Label buildChip(String text) {
        Label chip = new Label(text);
        chip.getStyleClass().add("chip");
        return chip;
    }

    private void fillExamples(List<String> examples) {
        exampleBox.getChildren().clear();
        if (examples == null || examples.isEmpty()) {
            Label none = new Label("No examples available.");
            none.getStyleClass().add("example-text");
            exampleBox.getChildren().add(none);
            return;
        }
        for (String example : examples) {
            Label label = new Label(example);
            label.getStyleClass().add("example-text");
            label.setWrapText(true);
            exampleBox.getChildren().add(label);
        }
    }

    /**
     * Parses a comma-separated string into a list of trimmed non-empty strings.
     * <p>
     * Splits input by comma delimiter, trims each part, and filters out empty strings.
     * </p>
     *
     * @param text The comma-separated input string (null or empty returns empty list)
     * @return A list of parsed and trimmed non-empty strings
     */
    private List<String> parseCommaList(String text) {
        if (text == null || text.trim().isEmpty()) {
            return List.of();
        }
        String[] parts = text.split(",");
        List<String> results = new ArrayList<>();
        for (String part : parts) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                results.add(trimmed);
            }
        }
        return results;
    }

    /**
     * Parses a newline-separated string into a list of trimmed non-empty strings.
     * <p>
     * Splits input by newline delimiters (Unix/Windows), trims each line, and filters out empty strings.
     * </p>
     *
     * @param text The newline-separated input string (null or empty returns empty list)
     * @return A list of parsed and trimmed non-empty lines
     */
    private List<String> parseLines(String text) {
        if (text == null || text.trim().isEmpty()) {
            return List.of();
        }
        String[] parts = text.split("\\r?\\n");
        List<String> results = new ArrayList<>();
        for (String part : parts) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                results.add(trimmed);
            }
        }
        return results;
    }

    private void toggleFavorites() {
        showFavoritesOnly = !showFavoritesOnly;
        favoritesToggle.setText(showFavoritesOnly ? "Show All" : "Show Favorites");
        refreshList(searchField.getText());
    }

    /**
     * Toggles between light and dark mode themes.
     * <p>
     * Removes current theme style class and applies the opposite theme (light ↔ dark).
     * Updates the theme toggle button text to reflect the opposite mode.
     * </p>
     */
    private void toggleTheme() {
        darkMode = !darkMode;
        root.getStyleClass().removeAll("theme-light", "theme-dark");
        root.getStyleClass().add(darkMode ? "theme-dark" : "theme-light");
        themeToggle.setText(darkMode ? "Light Mode" : "Dark Mode");
    }

    /**
     * Clears the search field and resets the display.
     * <p>
     * Empties the search field, refreshes the list to show all words, and shows the empty state message.
     * </p>
     */
    private void clearSearch() {
        searchField.clear();
        refreshList("");
        showEmptyState();
    }

    private String buildMeta(WordEntry entry) {
        List<String> parts = new ArrayList<>();
        if (!entry.partOfSpeech().isBlank()) {
            parts.add(entry.partOfSpeech());
        }
        if (!entry.difficulty().isBlank()) {
            parts.add(entry.difficulty());
        }
        return parts.isEmpty() ? "" : String.join(" | ", parts);
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
        alert.setHeaderText(null);
        alert.setTitle(title);
        alert.showAndWait();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setHeaderText(null);
        alert.setTitle(title);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}