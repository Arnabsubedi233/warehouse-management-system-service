package uk.ac.bnu.wms.inventory.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class StockItemTest {

    @Test
    void shouldIdentifyLowStockWhenThresholdIsReached() {
        StockItem item = new StockItem(
            UUID.randomUUID(),
            "BNU-TEST-1",
            "Test Item",
            UUID.randomUUID(),
            new BigDecimal("9.99"),
            5,
            5
        );

        assertEquals(StockStatus.LOW, item.calculateStatus());
    }

    @Test
    void shouldAllocateStockWhenEnoughQuantityExists() {
        StockItem item = new StockItem(
            UUID.randomUUID(),
            "BNU-TEST-2",
            "Test Item",
            UUID.randomUUID(),
            new BigDecimal("9.99"),
            10,
            3
        );

        item.allocateStock(4);

        assertEquals(6, item.getQuantityOnHand());
    }

    @Test
    void shouldRejectAllocationThatExceedsAvailableStock() {
        StockItem item = new StockItem(
            UUID.randomUUID(),
            "BNU-TEST-3",
            "Test Item",
            UUID.randomUUID(),
            new BigDecimal("9.99"),
            2,
            1
        );

        assertThrows(IllegalStateException.class, () -> item.allocateStock(3));
    }
}
