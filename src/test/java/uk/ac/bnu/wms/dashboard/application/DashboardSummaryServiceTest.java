package uk.ac.bnu.wms.dashboard.application;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import uk.ac.bnu.wms.finance.infrastructure.InMemoryFinancialTransactionRepository;
import uk.ac.bnu.wms.inventory.infrastructure.InMemoryStockItemRepository;
import uk.ac.bnu.wms.orders.infrastructure.InMemoryCustomerOrderRepository;
import uk.ac.bnu.wms.supplier.infrastructure.InMemorySupplierRepository;

class DashboardSummaryServiceTest {

    @Test
    void shouldSummariseSeedData() {
        DashboardSummaryService service = new DashboardSummaryService(
            new InMemorySupplierRepository(),
            new InMemoryStockItemRepository(),
            new InMemoryCustomerOrderRepository(),
            new InMemoryFinancialTransactionRepository()
        );

        var response = service.summarise();

        assertEquals(2, response.activeSuppliers());
        assertEquals(4, response.trackedItems());
        assertEquals(2, response.lowStockItems());
        assertEquals(2, response.openOrders());
        assertEquals("725.00", response.openOrderValue().toPlainString());
        assertEquals("525.00", response.netCashPosition().toPlainString());
    }
}

