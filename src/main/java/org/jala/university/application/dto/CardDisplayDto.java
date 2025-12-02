package org.jala.university.application.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jala.university.domain.enums.CardStatus;
import org.jala.university.domain.enums.CardType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CardDisplayDto {
    private UUID id;
    private String cardNumber;
    private String cardholderName; // Combined first and last name
    private CardType cardType;
    private CardStatus status;
    private LocalDate expirationDate;
    private UUID userId;
    private String cvv;
    private String pin;
    private BigDecimal creditLimit;
    private BigDecimal availableCredit;
    private LocalDate cutoffDate;
    private LocalDate paymentDueDate;
    private BigDecimal interestRate;
    private UUID associatedAccountId;
    private BigDecimal dailyWithdrawalLimit;
    private BigDecimal currentDailyWithdrawn;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
