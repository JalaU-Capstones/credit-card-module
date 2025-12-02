package org.jala.university.presentation;

import org.springframework.stereotype.Service;

/**
 * Interface for a service that provides alert dialogs.
 */
@Service
public interface AlertService {
    /**
     * Displays an information alert.
     *
     * @param title   The title of the alert window.
     * @param message The message to be displayed.
     */
    void showInformation(String title, String message);

    /**
     * Displays a warning alert.
     *
     * @param title   The title of the alert window.
     * @param message The message to be displayed.
     */
    void showWarning(String title, String message);

    /**
     * Displays an error alert.
     *
     * @param title   The title of the alert window.
     * @param message The message to be displayed.
     */
    void showError(String title, String message);

    /**
     * Displays a success confirmation alert.
     *
     * @param title   The title of the alert window.
     * @param message The message to be displayed.
     */
    void showSuccess(String title, String message);
}
