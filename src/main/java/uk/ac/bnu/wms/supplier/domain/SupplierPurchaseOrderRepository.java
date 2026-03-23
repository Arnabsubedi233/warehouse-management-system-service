package uk.ac.bnu.wms.supplier.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SupplierPurchaseOrderRepository {

    List<SupplierPurchaseOrder> findAll();

    List<SupplierPurchaseOrder> findBySupplierId(UUID supplierId);

    Optional<SupplierPurchaseOrder> findById(UUID purchaseOrderId);

    SupplierPurchaseOrder save(SupplierPurchaseOrder purchaseOrder);
}
