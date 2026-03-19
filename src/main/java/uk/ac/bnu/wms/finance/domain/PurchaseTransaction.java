package uk.ac.bnu.wms.finance.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public final class PurchaseTransaction extends FinancialTransaction {

    public PurchaseTransaction(UUID id, String description, LocalDate occurredOn, BigDecimal amount) {
        super(id, description, occurredOn, amount);
    }

    @Override
    public BigDecimal signedAmount() {
        return getAmount().negate();
    }

    @Override
    public String transactionType() {
        return "PURCHASE";
    }
}

