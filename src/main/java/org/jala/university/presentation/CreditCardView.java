package org.jala.university.presentation;

import lombok.Getter;
import org.jala.university.commons.presentation.View;

/**
 * Enumerates the different views (FXML files) used in the Credit Card Module application.
 * Each enum constant represents a specific screen or form within the application
 * and provides a {@link View} object containing its FXML file path.
 */
@Getter
public enum CreditCardView {
    /**
     * Represents the main application view.
     */
    MAIN("/main-view.fxml"),
    /**
     * Represents the credit card application form view.
     */
    FORMULARIO("/Formulario.fxml"),
    /**
     * Represents the attached document management view.
     */
    ATTACHED_DOCUMENT("/attached_document_view.fxml"),
    /**
     * Represents the credit card details or control view.
     */
    CREDIT_CARD("/credit-card-view.fxml"),
    /**
     * Represents the credit limit control view.
     */
    CREDIT_LIMIT_CONTROL("/credit-limit-control-view.fxml"),
    /**
     * Represents a generic form view. (Consider if this is distinct from FORMULARIO).
     */
    FORM("/form-view.fxml"),
    /**
     * Represents the user's notification inbox view.
     */
    INBOX("/inbox-view.fxml"),
    /**
     * Represents the Official Credit view.
     */
    OFFICIALCREDIT("/credit-officer-view.fxml"),
    /**
     * Represents the receipts views.
     */
    RECEIPT_VIEW("/receipt-view.fxml"),
    /**
     * Represents the transaction history view.
     */
    TRANSACTION_HISTORY("/transaction-history-view.fxml");

    /**
     * The {@link View} object associated with this enum constant,
     * encapsulating the FXML file path.
     */
    private final View view;

    /**
     * Constructs a {@code CreditCardView} enum constant with the specified FXML file name.
     *
     * @param fileName The path to the FXML file for this view.
     */
    CreditCardView(String fileName) {
        this.view = new View(fileName);
    }

    // Manually added getter for 'view' to resolve "cannot find symbol" errors
    public View getView() {
        return this.view;
    }
}
