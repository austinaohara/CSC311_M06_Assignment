package edu.farmingdale.csc311_m06_assignment;

import javafx.beans.binding.Bindings;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.chrono.IsoChronology;
import java.util.regex.Pattern;
import javafx.util.StringConverter;

public class RegistrationController {

    private static final Pattern NAME_PATTERN = Pattern.compile("^[A-Za-z][A-Za-z' -]{1,24}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@(?:farmingdale\\.edu|rams\\.farmingdale\\.edu)$", Pattern.CASE_INSENSITIVE);
    private static final Pattern ZIP_PATTERN = Pattern.compile("^\\d{5}$");
    private static final DateTimeFormatter DOB_FORMATTER = DateTimeFormatter.ofPattern("MM/dd/uuuu")
            .withResolverStyle(ResolverStyle.STRICT)
            .withChronology(IsoChronology.INSTANCE);
    private static final PseudoClass INVALID_PSEUDO_CLASS = PseudoClass.getPseudoClass("invalid");
    private static final PseudoClass VALID_PSEUDO_CLASS = PseudoClass.getPseudoClass("valid");

    @FXML
    private TextField firstNameField;
    @FXML
    private TextField lastNameField;
    @FXML
    private TextField emailField;
    @FXML
    private DatePicker dobPicker;
    @FXML
    private TextField zipCodeField;
    @FXML
    private Label firstNameMessage;
    @FXML
    private Label lastNameMessage;
    @FXML
    private Label emailMessage;
    @FXML
    private Label dobMessage;
    @FXML
    private Label zipCodeMessage;
    @FXML
    private Button addButton;

    @FXML
    private void initialize() {
        configureDatePicker();

        dobPicker.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                dobPicker.getEditor().setText(newValue.format(DOB_FORMATTER));
                validateDateOfBirth();
            }
        });

        addFocusValidation(firstNameField, this::validateFirstName);
        addFocusValidation(lastNameField, this::validateLastName);
        addFocusValidation(emailField, this::validateEmail);
        addFocusValidation(dobPicker.getEditor(), this::validateDateOfBirth);
        addFocusValidation(zipCodeField, this::validateZipCode);

        addButton.disableProperty().bind(Bindings.createBooleanBinding(
                () -> !(validateFirstName() && validateLastName() && validateEmail() && validateDateOfBirth() && validateZipCode()),
                firstNameField.textProperty(),
                lastNameField.textProperty(),
                emailField.textProperty(),
                dobPicker.getEditor().textProperty(),
                zipCodeField.textProperty()
        ));
    }

    private void configureDatePicker() {
        dobPicker.setEditable(true);
        dobPicker.getEditor().setPromptText("MM/DD/YYYY");
        dobPicker.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalDate date) {
                return date == null ? "" : DOB_FORMATTER.format(date);
            }

            @Override
            public LocalDate fromString(String value) {
                if (value == null || value.trim().isEmpty()) {
                    return null;
                }
                return LocalDate.parse(value.trim(), DOB_FORMATTER);
            }
        });
        dobPicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setDisable(empty || item.isAfter(LocalDate.now()));
            }
        });
    }

    private void addFocusValidation(TextField field, ValidationAction action) {
        field.focusedProperty().addListener((observable, oldValue, isFocused) -> {
            if (!isFocused) {
                action.validate();
            }
        });
    }

    private boolean validateFirstName() {
        return validateField(firstNameField, firstNameMessage, NAME_PATTERN,
                "Enter 2 to 25 letters for the first name.");
    }

    private boolean validateLastName() {
        return validateField(lastNameField, lastNameMessage, NAME_PATTERN,
                "Enter 2 to 25 letters for the last name.");
    }

    private boolean validateEmail() {
        return validateField(emailField, emailMessage, EMAIL_PATTERN,
                "Use a valid Farmingdale email address.");
    }

    private boolean validateZipCode() {
        return validateField(zipCodeField, zipCodeMessage, ZIP_PATTERN,
                "Enter a 5-digit zip code.");
    }

    private boolean validateDateOfBirth() {
        String value = dobPicker.getEditor().getText().trim();
        boolean valid = false;

        if (!value.isEmpty()) {
            try {
                LocalDate parsedDate = LocalDate.parse(value, DOB_FORMATTER);
                valid = parsedDate.format(DOB_FORMATTER).equals(value) && !parsedDate.isAfter(LocalDate.now());
                if (valid) {
                    dobPicker.setValue(parsedDate);
                } else {
                    dobPicker.setValue(null);
                }
            } catch (DateTimeParseException ignored) {
                valid = false;
                dobPicker.setValue(null);
            }
        } else {
            dobPicker.setValue(null);
        }

        updateDatePickerStatus(valid, "Use MM/DD/YYYY format.");
        return valid;
    }

    /**
     * Validates a text field against a regex pattern and updates the matching status label.
     *
     * @param field the text field being validated
     * @param messageLabel the label that displays the validation result
     * @param pattern the regex rule used for validation
     * @param invalidMessage the message shown when the value is invalid
     * @return {@code true} when the text matches the supplied pattern; otherwise {@code false}
     * @throws NullPointerException if any required UI reference is missing from the FXML
     */
    private boolean validateField(TextField field, Label messageLabel, Pattern pattern, String invalidMessage) {
        boolean valid = pattern.matcher(field.getText().trim()).matches();
        updateStatus(field, messageLabel, valid, invalidMessage);
        return valid;
    }

    private void updateStatus(TextField field, Label messageLabel, boolean valid, String invalidMessage) {
        field.pseudoClassStateChanged(INVALID_PSEUDO_CLASS, !valid);
        field.pseudoClassStateChanged(VALID_PSEUDO_CLASS, valid);
        messageLabel.setText(valid ? "Valid" : invalidMessage);
        messageLabel.setTextFill(valid ? Color.web("#1f7a46") : Color.web("#b42318"));
    }

    private void updateDatePickerStatus(boolean valid, String invalidMessage) {
        dobPicker.pseudoClassStateChanged(INVALID_PSEUDO_CLASS, !valid);
        dobPicker.pseudoClassStateChanged(VALID_PSEUDO_CLASS, valid);
        dobPicker.getEditor().pseudoClassStateChanged(INVALID_PSEUDO_CLASS, !valid);
        dobPicker.getEditor().pseudoClassStateChanged(VALID_PSEUDO_CLASS, valid);
        dobMessage.setText(valid ? "Valid" : invalidMessage);
        dobMessage.setTextFill(valid ? Color.web("#1f7a46") : Color.web("#b42318"));
    }

    @FXML
    private void handleAdd() throws IOException {
        if (validateFirstName() && validateLastName() && validateEmail() && validateDateOfBirth() && validateZipCode()) {
            // Only switch views after every field passes its validation rule.
            Stage stage = (Stage) addButton.getScene().getWindow();
            RegistrationApplication.switchScene(stage, "confirmation-view.fxml");
        }
    }

    @FunctionalInterface
    private interface ValidationAction {
        boolean validate();
    }
}
