package uk.ac.bnu.wms.finance.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class FinancialTransactionTest {

    @Test
    void purchaseTransactionShouldReduceCashPosition() {
        PurchaseTransaction transaction = new PurchaseTransaction(
            UUID.randomUUID(),
            "Purchase order",
            LocalDate.of(2026, 3, 19),
            new BigDecimal("150.00")
        );

        assertEquals("PURCHASE", transaction.transactionType());
        assertEquals("-150.00", transaction.signedAmount().toPlainString());
    }

    @Test
    void saleTransactionShouldIncreaseCashPosition() {
        SaleTransaction transaction = new SaleTransaction(
            UUID.randomUUID(),
            "Customer order",
            LocalDate.of(2026, 3, 19),
            new BigDecimal("220.00")
        );

        assertEquals("SALE", transaction.transactionType());
        assertEquals("220.00", transaction.signedAmount().toPlainString());
    }
}

