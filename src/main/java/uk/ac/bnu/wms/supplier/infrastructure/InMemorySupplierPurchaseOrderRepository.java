package uk.ac.bnu.wms.supplier.infrastructure;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;
import uk.ac.bnu.wms.supplier.domain.SupplierPurchaseOrder;
import uk.ac.bnu.wms.supplier.domain.SupplierPurchaseOrderLine;
import uk.ac.bnu.wms.supplier.domain.SupplierPurchaseOrderRepository;
import uk.ac.bnu.wms.supplier.domain.SupplierPurchaseOrderStatus;

@Repository
public class InMemorySupplierPurchaseOrderRepository implements SupplierPurchaseOrderRepository {

    private final Map<UUID, SupplierPurchaseOrder> purchaseOrders = new LinkedHashMap<>();

    public InMemorySupplierPurchaseOrderRepository() {
        save(new SupplierPurchaseOrder(
            UUID.fromString("9a67c641-c09d-4468-8e7a-65ef4ac9f84c"),
            UUID.fromString("8d7277f1-4452-4d96-bdc2-e7b0e77e87f1"),
            LocalDate.of(2026, 3, 2),
            SupplierPurchaseOrderStatus.DELIVERED,
            LocalDate.of(2026, 3, 4),
            List.of(new SupplierPurchaseOrderLine(
                UUID.fromString("a46cb636-3d08-46d1-a2f6-e9cc90f2fb6c"),
                "Steel Bolts",
                192,
                new BigDecimal("2.50")
            ))
        ));
        save(new SupplierPurchaseOrder(
            UUID.fromString("7ed6f940-5c82-422f-93f1-bf40fe364898"),
            UUID.fromString("b8b0bf0e-7e92-4c90-9f3d-35a86f3d2f34"),
            LocalDate.of(2026, 3, 8),
            SupplierPurchaseOrderStatus.DELIVERED,
            LocalDate.of(2026, 3, 10),
            List.of(new SupplierPurchaseOrderLine(
                UUID.fromString("df98a7fa-6868-4f6a-9b82-cdfef5b24071"),
                "Safety Gloves",
                30,
                new BigDecimal("4.00")
            ))
        ));
        save(new SupplierPurchaseOrder(
            UUID.fromString("bc7d48fe-2782-4afc-9116-bf5bc1b070c7"),
            UUID.fromString("8d7277f1-4452-4d96-bdc2-e7b0e77e87f1"),
            LocalDate.of(2026, 3, 18),
            SupplierPurchaseOrderStatus.PLACED,
            null,
            List.of(new SupplierPurchaseOrderLine(
                UUID.fromString("a46cb636-3d08-46d1-a2f6-e9cc90f2fb6c"),
                "Steel Bolts",
                40,
                new BigDecimal("2.45")
            ))
        ));
        save(new SupplierPurchaseOrder(
            UUID.fromString("d597964d-33e7-4fba-b691-3bbf51f3ea46"),
            UUID.fromString("b8b0bf0e-7e92-4c90-9f3d-35a86f3d2f34"),
            LocalDate.of(2026, 3, 20),
            SupplierPurchaseOrderStatus.IN_TRANSIT,
            null,
            List.of(new SupplierPurchaseOrderLine(
                UUID.fromString("06ba91fa-c0cc-449a-9cd9-7d5355209a03"),
                "Safety Helmet",
                8,
                new BigDecimal("24.90")
            ))
        ));
    }

    @Override
    public List<SupplierPurchaseOrder> findAll() {
        return List.copyOf(purchaseOrders.values());
    }

    @Override
    public List<SupplierPurchaseOrder> findBySupplierId(UUID supplierId) {
        return purchaseOrders.values().stream()
            .filter(order -> order.getSupplierId().equals(supplierId))
            .toList();
    }

    @Override
    public Optional<SupplierPurchaseOrder> findById(UUID purchaseOrderId) {
        return Optional.ofNullable(purchaseOrders.get(purchaseOrderId));
    }

    @Override
    public SupplierPurchaseOrder save(SupplierPurchaseOrder purchaseOrder) {
        purchaseOrders.put(purchaseOrder.getId(), purchaseOrder);
        return purchaseOrder;
    }
}
