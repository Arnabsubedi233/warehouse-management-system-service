package uk.ac.bnu.wms.finance.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public abstract class FinancialTransaction {

    private final UUID id;
    private final String description;
    private final LocalDate occurredOn;
    private final BigDecimal amount;

    protected FinancialTransaction(UUID id, String description, LocalDate occurredOn, BigDecimal amount) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.description = requireText(description, "description");
        this.occurredOn = Objects.requireNonNull(occurredOn, "occurredOn must not be null");
        this.amount = Objects.requireNonNull(amount, "amount must not be null");
    }

    public UUID getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getOccurredOn() {
        return occurredOn;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public abstract BigDecimal signedAmount();

    public abstract String transactionType();

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }
}

