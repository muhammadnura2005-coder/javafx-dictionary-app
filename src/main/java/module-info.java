module com.dictionary.app {
    requires javafx.controls;
    requires com.fasterxml.jackson.databind;

    exports com.dictionary;
    exports com.dictionary.model;
    exports com.dictionary.service;
    exports com.dictionary.exception;
    exports com.dictionary.storage;
    exports com.dictionary.validation;

    opens com.dictionary.model to com.fasterxml.jackson.databind;
}
