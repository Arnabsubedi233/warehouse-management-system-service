package uk.ac.bnu.wms.inventory.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import uk.ac.bnu.wms.finance.infrastructure.InMemoryFinancialTransactionRepository;
import uk.ac.bnu.wms.inventory.application.dto.CreateStockItemRequest;
import uk.ac.bnu.wms.inventory.application.dto.ReceiveStockRequest;
import uk.ac.bnu.wms.inventory.application.dto.UpdateStockItemRequest;
import uk.ac.bnu.wms.inventory.domain.StockStatus;
import uk.ac.bnu.wms.inventory.infrastructure.InMemoryStockItemRepository;
import uk.ac.bnu.wms.shared.application.BusinessRuleViolationException;
import uk.ac.bnu.wms.shared.application.ResourceNotFoundException;
import uk.ac.bnu.wms.supplier.infrastructure.InMemorySupplierRepository;

class InventoryApplicationServiceTest {

    @Test
    void shouldCreateStockItemForExistingSupplier() {
        InMemorySupplierRepository supplierRepository = new InMemorySupplierRepository();
        InventoryApplicationService service = new InventoryApplicationService(
            new InMemoryStockItemRepository(),
            supplierRepository,
            new InMemoryFinancialTransactionRepository()
        );

        var supplierId = supplierRepository.findAll().getFirst().getId();

        var response = service.createStockItem(new CreateStockItemRequest(
            "BNU-MASK-15",
            "Dust Mask",
            supplierId,
            new BigDecimal("3.10"),
            25,
            10
        ));

        assertEquals("BNU-MASK-15", response.sku());
        assertEquals("North Valley Industrial Supply", response.supplierName());
        assertEquals(5, service.listStockItems().size());
    }

    @Test
    void shouldRejectDuplicateSku() {
        InMemorySupplierRepository supplierRepository = new InMemorySupplierRepository();
        InventoryApplicationService service = new InventoryApplicationService(
            new InMemoryStockItemRepository(),
            supplierRepository,
            new InMemoryFinancialTransactionRepository()
        );

        var supplierId = supplierRepository.findAll().getFirst().getId();

        assertThrows(BusinessRuleViolationException.class, () -> service.createStockItem(new CreateStockItemRequest(
            "BNU-BOLT-100",
            "Duplicate Steel Bolts",
            supplierId,
            new BigDecimal("2.60"),
            20,
            10
        )));
    }

    @Test
    void shouldReceiveStockAndRecalculateStatus() {
        InMemoryFinancialTransactionRepository financialTransactionRepository = new InMemoryFinancialTransactionRepository();
        InventoryApplicationService service = new InventoryApplicationService(
            new InMemoryStockItemRepository(),
            new InMemorySupplierRepository(),
            financialTransactionRepository
        );

        var stockItemId = service.listLowStockAlerts().stream()
            .filter(item -> item.status() == StockStatus.OUT_OF_STOCK)
            .findFirst()
            .orElseThrow()
            .id();

        var response = service.receiveStock(stockItemId, new ReceiveStockRequest(12));

        assertEquals(12, response.quantityOnHand());
        assertEquals(StockStatus.NORMAL, response.status());
        assertEquals(5, financialTransactionRepository.findAll().size());
    }

    @Test
    void shouldUpdateStockItemDetails() {
        InMemorySupplierRepository supplierRepository = new InMemorySupplierRepository();
        InventoryApplicationService service = new InventoryApplicationService(
            new InMemoryStockItemRepository(),
            supplierRepository,
            new InMemoryFinancialTransactionRepository()
        );

        var stockItemId = service.listStockItems().getFirst().id();
        var supplierId = supplierRepository.findAll().get(1).getId();

        var response = service.updateStockItem(stockItemId, new UpdateStockItemRequest(
            "Heavy Duty Steel Bolts",
            supplierId,
            new BigDecimal("2.95"),
            25
        ));

        assertEquals("Heavy Duty Steel Bolts", response.name());
        assertEquals("Thames Safety Components", response.supplierName());
        assertEquals(25, response.reorderThreshold());
    }

    @Test
    void shouldRejectUnknownSupplierReference() {
        InventoryApplicationService service = new InventoryApplicationService(
            new InMemoryStockItemRepository(),
            new InMemorySupplierRepository(),
            new InMemoryFinancialTransactionRepository()
        );

        assertThrows(ResourceNotFoundException.class, () -> service.createStockItem(new CreateStockItemRequest(
            "BNU-NEW-1",
            "New Item",
            java.util.UUID.randomUUID(),
            new BigDecimal("1.00"),
            2,
            1
        )));
    }
}
