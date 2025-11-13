package org.jala.university.presentation.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import org.jala.university.domain.entity.CreditCardApplication; // Corrected import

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
    public void setApplication(final CreditCardApplication application) {
        idLabel.setText(application.getId().toString());
        dateLabel.setText(application.getCreatedAt().toLocalDate().toString());
        cardTypeLabel.setText(application.getCardTypeRequested()
                != null ? application.getCardTypeRequested().toString() : "N/A");
        commentsLabel.setText("No comments available");

        switch (application.getStatus().toLowerCase()) {
            case "approved":
                statusLabel.setStyle("-fx-text-fill: green;");
                break;
            case "rejected":
                statusLabel.setStyle("-fx-text-fill: red;");
                break;
            case "en_revision": // Assuming "under review" maps to "en_revision"
                statusLabel.setStyle("-fx-text-fill: orange;");
                break;
            default:
                statusLabel.setStyle("-fx-text-fill: black;"); // Default color
                break;
        }
    }
}
