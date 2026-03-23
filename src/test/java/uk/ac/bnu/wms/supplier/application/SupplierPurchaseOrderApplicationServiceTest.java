package uk.ac.bnu.wms.supplier.application;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import uk.ac.bnu.wms.finance.infrastructure.InMemoryFinancialTransactionRepository;
import uk.ac.bnu.wms.inventory.infrastructure.InMemoryStockItemRepository;
import uk.ac.bnu.wms.supplier.application.dto.CreateSupplierPurchaseOrderLineRequest;
import uk.ac.bnu.wms.supplier.application.dto.CreateSupplierPurchaseOrderRequest;
import uk.ac.bnu.wms.supplier.domain.SupplierPurchaseOrderStatus;
import uk.ac.bnu.wms.supplier.infrastructure.InMemorySupplierPurchaseOrderRepository;
import uk.ac.bnu.wms.supplier.infrastructure.InMemorySupplierRepository;

class SupplierPurchaseOrderApplicationServiceTest {

    @Test
    void shouldCreatePlacedPurchaseOrderForSupplierStock() {
        InMemorySupplierPurchaseOrderRepository purchaseOrderRepository = new InMemorySupplierPurchaseOrderRepository();
        SupplierPurchaseOrderApplicationService service = new SupplierPurchaseOrderApplicationService(
            purchaseOrderRepository,
            new InMemorySupplierRepository(),
            new InMemoryStockItemRepository(),
            new InMemoryFinancialTransactionRepository()
        );

        var response = service.createPurchaseOrder(
            UUID.fromString("8d7277f1-4452-4d96-bdc2-e7b0e77e87f1"),
            new CreateSupplierPurchaseOrderRequest(List.of(
                new CreateSupplierPurchaseOrderLineRequest(
                    UUID.fromString("a46cb636-3d08-46d1-a2f6-e9cc90f2fb6c"),
                    25,
                    new BigDecimal("2.40")
                )
            ))
        );

        assertEquals(SupplierPurchaseOrderStatus.PLACED, response.status());
        assertEquals("60.00", response.totalValue().toPlainString());
        assertEquals(5, purchaseOrderRepository.findAll().size());
    }

    @Test
    void shouldReceiveDeliveryAndRecordInventoryAndFinanceEffects() {
        InMemorySupplierPurchaseOrderRepository purchaseOrderRepository = new InMemorySupplierPurchaseOrderRepository();
        InMemoryStockItemRepository stockItemRepository = new InMemoryStockItemRepository();
        InMemoryFinancialTransactionRepository financialTransactionRepository = new InMemoryFinancialTransactionRepository();
        SupplierPurchaseOrderApplicationService service = new SupplierPurchaseOrderApplicationService(
            purchaseOrderRepository,
            new InMemorySupplierRepository(),
            stockItemRepository,
            financialTransactionRepository
        );

        var inTransitOrderId = purchaseOrderRepository.findAll().stream()
            .filter(order -> order.getStatus() == SupplierPurchaseOrderStatus.IN_TRANSIT)
            .findFirst()
            .orElseThrow()
            .getId();

        var response = service.receiveDelivery(inTransitOrderId);

        assertEquals(SupplierPurchaseOrderStatus.DELIVERED, response.status());
        assertEquals(23, stockItemRepository.findById(UUID.fromString("06ba91fa-c0cc-449a-9cd9-7d5355209a03"))
            .orElseThrow()
            .getQuantityOnHand());
        assertEquals(5, financialTransactionRepository.findAll().size());
    }
}
