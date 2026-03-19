package uk.ac.bnu.wms.inventory.application.dto;

import java.math.BigDecimal;
import java.util.UUID;
import uk.ac.bnu.wms.inventory.domain.StockStatus;

public record StockItemResponse(
    UUID id,
    String sku,
    String name,
    UUID supplierId,
    String supplierName,
    BigDecimal unitCost,
    int quantityOnHand,
    int reorderThreshold,
    StockStatus status
) {
}

