package uk.ac.bnu.wms.supplier.application.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record SupplierPurchaseOrderLineResponse(
    UUID stockItemId,
    String productName,
    int quantity,
    BigDecimal unitCost,
    BigDecimal lineTotal
) {
}
