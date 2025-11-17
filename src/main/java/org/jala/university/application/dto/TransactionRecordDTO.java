package org.jala.university.application.dto;

/**
 * Represents the data of a single transaction record formatted for display in the user interface.
 * This is an immutable Data Transfer Object (DTO) used to pass information from the
 * application layer to the presentation layer without exposing domain entities.
 */
public final class TransactionRecordDTO {
// Step 3: REFACTOR add proper documentation
    private final String formattedDate;
    private final String sourceName;
    private final String type;
    private final String amount;
    private final String state;
    private final String resultingBalance;

    /**
     * Constructs a new TransactionRecordDTO.
     *
     * @param formattedDate    The transaction date, formatted as a String for display.
     * @param sourceName       The name of the merchant or transaction source.
     * @param type             The type of transaction (e.g., "Compra", "Retiro").
     * @param amount           The transaction amount, formatted as a String.
     * @param state            The status of the transaction (e.g., "APROBADA").
     * @param resultingBalance The resulting card balance after the transaction, formatted as a String.
     */
    public TransactionRecordDTO(
            String formattedDate,
            String sourceName,
            String type,
            String amount,
            String state,
            String resultingBalance) {
        this.formattedDate = formattedDate;
        this.sourceName = sourceName;
        this.type = type;
        this.amount = amount;
        this.state = state;
        this.resultingBalance = resultingBalance;
    }

    /**
     * @return The formatted transaction date.
     */
    public String getFormattedDate() {
        return formattedDate;
    }

    /**
     * @return The name of the transaction source.
     */
    public String getSourceName() {
        return sourceName;
    }

    /**
     * @return The type of the transaction.
     */
    public String getType() {
        return type;
    }

    /**
     * @return The formatted transaction amount.
     */
    public String getAmount() {
        return amount;
    }

    /**
     * @return The state of the transaction.
     */
    public String getState() {
        return state;
    }

    /**
     * @return The formatted resulting balance.
     */
    public String getResultingBalance() {
        return resultingBalance;
    }
}
