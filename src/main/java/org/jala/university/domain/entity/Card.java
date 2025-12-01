package org.jala.university.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.jala.university.domain.enums.CardStatus;
import org.jala.university.domain.enums.CardType;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "cards")
public class Card extends BaseEntity {

    private static final int CVV_PIN_LENGTH = 4;
    private static final int CREDIT_LIMIT_PRECISION = 15;
    private static final int CREDIT_LIMIT_SCALE = 2;
    private static final int INTEREST_RATE_PRECISION = 5;
    private static final int INTEREST_RATE_SCALE = 2;
    private static final int DAILY_WITHDRAWAL_LIMIT_PRECISION = 15;
    private static final int DAILY_WITHDRAWAL_LIMIT_SCALE = 2;
    private static final int CURRENT_DAILY_WITHDRAWN_PRECISION = 15;
    private static final int CURRENT_DAILY_WITHDRAWN_SCALE = 2;

    // ===== COMMON FIELDS =====
    @Column(name = "card_number", unique = true, nullable = false)
    private String cardNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "card_type", nullable = false)
    private CardType cardType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private CardStatus status;

    @Column(name = "expiration_date", nullable = false)
    private LocalDate expirationDate;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "cvv", length = CVV_PIN_LENGTH)
    private String cvv;

    @Column(name = "pin", length = CVV_PIN_LENGTH)
    private String pin;

    // ===== CREDIT-SPECIFIC FIELDS =====
    @Column(name = "credit_limit", precision = CREDIT_LIMIT_PRECISION, scale = CREDIT_LIMIT_SCALE)
    private BigDecimal creditLimit;

    @Column(name = "available_credit", precision = CREDIT_LIMIT_PRECISION, scale = CREDIT_LIMIT_SCALE)
    private BigDecimal availableCredit;

    @Column(name = "cutoff_date")
    private LocalDate cutoffDate;

    @Column(name = "payment_due_date")
    private LocalDate paymentDueDate;

    @Column(name = "interest_rate", precision = INTEREST_RATE_PRECISION, scale = INTEREST_RATE_SCALE)
    private BigDecimal interestRate;

    // ===== DEBIT-SPECIFIC FIELDS =====
    @Column(name = "associated_account_id")
    private UUID associatedAccountId;

    @Column(name = "daily_withdrawal_limit",
            precision = DAILY_WITHDRAWAL_LIMIT_PRECISION, scale = DAILY_WITHDRAWAL_LIMIT_SCALE)
    private BigDecimal dailyWithdrawalLimit;

    @Column(name = "current_daily_withdrawn",
            precision = CURRENT_DAILY_WITHDRAWN_PRECISION, scale = CURRENT_DAILY_WITHDRAWN_SCALE)
    private BigDecimal currentDailyWithdrawn;
}
