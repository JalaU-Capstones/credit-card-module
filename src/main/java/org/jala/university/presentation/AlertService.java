package org.jala.university.presentation;

public interface AlertService {
    void showInformation(String title, String message);
    void showWarning(String title, String message);
    void showError(String title, String message);
    void showSuccess(String title, String message);
}
