package org.jala.university.presentation.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import org.jala.university.domain.entity.Application;

/**
 * Controller for the application detail view.
 * This class is final to prevent extension.
 */
public final class ApplicationDetailController {

    @FXML
    private Label idLabel;
    @FXML
    private Label dateLabel;
    @FXML
    private Label cardTypeLabel;
    @FXML
    private Label statusLabel;
    @FXML
    private Label commentsLabel;

    /**
     * Sets the application details to be displayed.
     *
     * @param application The application to display.
     */
    public void setApplication(final Application application) {
        idLabel.setText(application.getId().toString());
        dateLabel.setText(application.getSubmissionDate().toString());
        cardTypeLabel.setText(application.getCardType());
        statusLabel.setText(application.getStatus());
        commentsLabel.setText(application.getComments());

        switch (application.getStatus().toLowerCase()) {
            case "approved":
                statusLabel.setStyle("-fx-text-fill: green;");
                break;
            case "rejected":
                statusLabel.setStyle("-fx-text-fill: red;");
                break;
            case "under review":
                statusLabel.setStyle("-fx-text-fill: orange;");
                break;
            default:
                break;
        }
    }
}
