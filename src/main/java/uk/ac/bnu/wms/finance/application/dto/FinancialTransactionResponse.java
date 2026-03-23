package uk.ac.bnu.wms.finance.application.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record FinancialTransactionResponse(
    UUID id,
    String description,
    LocalDate occurredOn,
    BigDecimal amount,
    BigDecimal signedAmount,
    String transactionType
) {
}
