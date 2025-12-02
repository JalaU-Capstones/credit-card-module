package org.jala.university.application.mapper;

import org.jala.university.application.dto.TransactionRecordDTO;
import org.jala.university.domain.entity.TransactionRecord;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Handles the mapping between {@link TransactionRecord}
 * domain entities and {@link TransactionRecordDTO} data transfer objects.
 * This class is managed by Spring as a Component bean.
 */
@Component
public class TransactionRecordMapper {
    /**
     * A constant formatter for dates, ensuring a consistent "dd/MM/yyyy HH:mm" format.
     * Declared as static and final for efficiency, avoiding re-creation on every method call.
     */
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /**
     * Converts a {@link TransactionRecord} entity into a {@link TransactionRecordDTO}.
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
                entity.getUserId(), // Map userId
                formattedDate,
                entity.getSourceName(),
                entity.getType().toString(),
                amount,
                entity.getState().toString(),
                resultingBalance
        );
    }
}
