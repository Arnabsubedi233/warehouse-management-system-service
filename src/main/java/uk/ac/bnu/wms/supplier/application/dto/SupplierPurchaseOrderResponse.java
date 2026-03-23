package uk.ac.bnu.wms.supplier.application.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import uk.ac.bnu.wms.supplier.domain.SupplierPurchaseOrderStatus;

public record SupplierPurchaseOrderResponse(
    UUID id,
    UUID supplierId,
    String supplierName,
    LocalDate orderedOn,
    LocalDate deliveredOn,
    SupplierPurchaseOrderStatus status,
    BigDecimal totalValue,
    List<SupplierPurchaseOrderLineResponse> orderLines
) {
}
