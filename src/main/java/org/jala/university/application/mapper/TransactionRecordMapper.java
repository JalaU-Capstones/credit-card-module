package org.jala.university.application.mapper;

import org.jala.university.application.dto.TransactionRecordDTO;
import org.jala.university.domain.entity.TransactionRecord;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

// Step 2: Green. Minimal and functional code.
public final class TransactionRecordMapper {

    public TransactionRecordDTO toDTO(TransactionRecord entity) {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        String formattedDate = entity.getDate().format(formatter);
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
