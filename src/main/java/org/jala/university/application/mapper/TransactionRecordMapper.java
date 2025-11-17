package org.jala.university.application.mapper;

import org.jala.university.application.dto.TransactionRecordDTO;
import org.jala.university.domain.entity.TransactionRecord;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Handles the mapping between {@link TransactionRecord}
 * domain entities and {@link TransactionRecordDTO} data transfer objects.
 * This class is responsible for data conversion and presentation-layer formatting.
 */
public final class TransactionRecordMapper {
// Step 3: REFACTOR
    /**
     * A constant formatter for dates, ensuring a consistent "dd/MM/yyyy HH:mm" format.
     * Declared as static and final for efficiency, avoiding re-creation on every method call.
     */
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /**
     * Converts a {@link TransactionRecord} entity into a {@link TransactionRecordDTO}.
     * Formats the {@code LocalDateTime} into a "dd/MM/yyyy HH:mm" string.
     * Formats the {@code Double} amounts into strings with two decimal places, a '$' prefix,
     * and using a period as the decimal separator (via {@code Locale.US}).
     * Converts the transaction type and state enums to their user-friendly string representation.
     *
     * If the input entity is null, this method returns null.
     *
     * @param entity The {@link TransactionRecord} domain entity to convert.
     * @return A fully populated {@link TransactionRecordDTO}
     * ready for the presentation layer, or {@code null} if the input was null.
     */
    public TransactionRecordDTO toDTO(TransactionRecord entity) {
        if (entity == null) {
            return null;
        }

        String formattedDate = entity.getDate().format(DATE_TIME_FORMATTER);
        String amount = "$" + String.format(Locale.US, "%.2f", entity.getAmount());
        String resultingBalance = "$" + String.format(Locale.US, "%.2f", entity.getResultingBalance());

        return new TransactionRecordDTO(
                formattedDate,
                entity.getSourceName(),
                entity.getType().toString(),
                amount,
                entity.getState().toString(),
                resultingBalance
        );
    }
}
