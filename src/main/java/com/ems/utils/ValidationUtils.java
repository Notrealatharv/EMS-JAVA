package com.ems.utils;

import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Utility class for input validation and common dialog helpers.
 * Provides regex-based validation for phone, email, and other fields.
 */
public class ValidationUtils {

    // Regex patterns for field validation
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[+]?[0-9]{10,15}$");
    private static final Pattern NAME_PATTERN =
            Pattern.compile("^[A-Za-z ]{2,50}$");

    /** Validate email format */
    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /** Validate phone number format (10-15 digits, optional + prefix) */
    public static boolean isValidPhone(String phone) {
        return phone != null && PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    /** Validate name contains only letters and spaces, 2-50 chars */
    public static boolean isValidName(String name) {
        return name != null && NAME_PATTERN.matcher(name.trim()).matches();
    }

    /** Validate age is within reasonable employee range */
    public static boolean isValidAge(int age) {
        return age >= 18 && age <= 70;
    }

    /** Check if a string is null or empty/blank */
    public static boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    /** Validate salary is a positive number */
    public static boolean isValidSalary(double salary) {
        return salary > 0;
    }

    /**
     * Show an error alert dialog with the given title and message.
     */
    public static void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.getDialogPane().setMinWidth(400);
        alert.showAndWait();
    }

    /**
     * Show a success/info alert dialog.
     */
    public static void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Show a confirmation dialog and return the user's choice.
     */
    public static boolean showConfirmation(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText(title);
        alert.setContentText(message);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    /**
     * Show a warning alert dialog.
     */
    public static void showWarning(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Warning");
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Apply error styling to a text field to indicate invalid input.
     */
    public static void markFieldError(TextField field) {
        field.setStyle("-fx-border-color: #e74c3c; -fx-border-width: 2px; -fx-border-radius: 5px;");
    }

    /**
     * Remove error styling from a text field.
     */
    public static void clearFieldError(TextField field) {
        field.setStyle("");
    }
}
