package uk.ac.bnu.wms.inventory.application.dto;

import java.util.UUID;
import uk.ac.bnu.wms.inventory.domain.StockStatus;

public record LowStockAlertResponse(
    UUID id,
    String sku,
    String name,
    int quantityOnHand,
    int reorderThreshold,
    StockStatus status
) {
}

