package uk.ac.bnu.wms.supplier.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import uk.ac.bnu.wms.inventory.infrastructure.InMemoryStockItemRepository;
import uk.ac.bnu.wms.shared.application.BusinessRuleViolationException;
import uk.ac.bnu.wms.supplier.application.dto.CreateSupplierRequest;
import uk.ac.bnu.wms.supplier.application.dto.UpdateSupplierRequest;
import uk.ac.bnu.wms.supplier.infrastructure.InMemorySupplierPurchaseOrderRepository;
import uk.ac.bnu.wms.supplier.infrastructure.InMemorySupplierRepository;

class SupplierApplicationServiceTest {

    @Test
    void shouldCreateSupplierAsActive() {
        SupplierApplicationService service = new SupplierApplicationService(
            new InMemorySupplierRepository(),
            new InMemoryStockItemRepository(),
            new InMemorySupplierPurchaseOrderRepository()
        );

        var response = service.createSupplier(new CreateSupplierRequest(
            "Central Industrial Plastics",
            "Lina Ford",
            "lina.ford@cip.example",
            "+44 1494 100101"
        ));

        assertEquals("Central Industrial Plastics", response.name());
        assertEquals(true, response.active());
        assertEquals(4, service.listSuppliers().size());
    }

    @Test
    void shouldUpdateSupplierProfileAndStatus() {
        SupplierApplicationService service = new SupplierApplicationService(
            new InMemorySupplierRepository(),
            new InMemoryStockItemRepository(),
            new InMemorySupplierPurchaseOrderRepository()
        );

        var supplierId = service.listSuppliers().getFirst().id();

        var response = service.updateSupplier(supplierId, new UpdateSupplierRequest(
            "North Valley Industrial Supply",
            "Tina Morris",
            "support@nvis.example",
            "+44 1494 100999",
            false
        ));

        assertEquals("support@nvis.example", response.email());
        assertEquals("+44 1494 100999", response.phoneNumber());
        assertEquals(false, response.active());
    }

    @Test
    void shouldRejectDeletingSupplierThatStillOwnsStock() {
        SupplierApplicationService service = new SupplierApplicationService(
            new InMemorySupplierRepository(),
            new InMemoryStockItemRepository(),
            new InMemorySupplierPurchaseOrderRepository()
        );

        var supplierId = service.listSuppliers().getFirst().id();

        assertThrows(BusinessRuleViolationException.class, () -> service.deleteSupplier(supplierId));
    }
}
