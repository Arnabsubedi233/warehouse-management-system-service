package uk.ac.bnu.wms.finance.application;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import uk.ac.bnu.wms.finance.infrastructure.InMemoryFinancialTransactionRepository;

class FinanceApplicationServiceTest {

    @Test
    void shouldSummariseTransactions() {
        FinanceApplicationService service = new FinanceApplicationService(new InMemoryFinancialTransactionRepository());

        var response = service.getSummary(null, null, null);

        assertEquals("1125.00", response.salesTotal().toPlainString());
        assertEquals("600.00", response.purchaseTotal().toPlainString());
        assertEquals("525.00", response.netCashPosition().toPlainString());
        assertEquals(4, response.transactionCount());
    }

    @Test
    void shouldSummariseTransactionsForDateRangeAndType() {
        FinanceApplicationService service = new FinanceApplicationService(new InMemoryFinancialTransactionRepository());

        var response = service.getSummary(
            LocalDate.of(2026, 3, 1),
            LocalDate.of(2026, 3, 10),
            "PURCHASE"
        );

        assertEquals("0", response.salesTotal().toPlainString());
        assertEquals("600.00", response.purchaseTotal().toPlainString());
        assertEquals("-600.00", response.netCashPosition().toPlainString());
        assertEquals(2, response.transactionCount());
    }

    @Test
    void shouldFilterTransactionsForDateRangeAndType() {
        FinanceApplicationService service = new FinanceApplicationService(new InMemoryFinancialTransactionRepository());

        var response = service.listTransactions(
            LocalDate.of(2026, 3, 12),
            LocalDate.of(2026, 3, 12),
            "SALE"
        );

        assertEquals(1, response.size());
        assertEquals("Sale to Crown Build UK", response.getFirst().description());
    }
}
