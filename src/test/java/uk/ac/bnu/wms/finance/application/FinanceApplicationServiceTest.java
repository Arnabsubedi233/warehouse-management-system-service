package uk.ac.bnu.wms.finance.application;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import uk.ac.bnu.wms.finance.infrastructure.InMemoryFinancialTransactionRepository;

class FinanceApplicationServiceTest {

    @Test
    void shouldSummariseTransactions() {
        FinanceApplicationService service = new FinanceApplicationService(new InMemoryFinancialTransactionRepository());

        var response = service.getSummary();

        assertEquals("1125.00", response.salesTotal().toPlainString());
        assertEquals("600.00", response.purchaseTotal().toPlainString());
        assertEquals("525.00", response.netCashPosition().toPlainString());
        assertEquals(4, response.transactionCount());
    }
}
