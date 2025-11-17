package org.jala.university.application.dto;

/**
 * Data Transfer Object for a transaction record.
 * This class is used to transfer transaction data to the presentation layer.
 */
public final class TransactionRecordDTO {
// Step 2: GREEN Add dto minimun
    private final String formattedDate;
    private final String sourceName;
    private final String type;
    private final String amount;
    private final String state;
    private final String resultingBalance;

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

    public String getFormattedDate() {
        return formattedDate;
    }

    public String getSourceName() {
        return sourceName;
    }

    public String getType() {
        return type;
    }

    public String getAmount() {
        return amount;
    }

    public String getState() {
        return state;
    }

    public String getResultingBalance() {
        return resultingBalance;
    }
}
