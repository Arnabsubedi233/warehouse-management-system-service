package uk.ac.bnu.wms.supplier.application.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.UUID;

public record CreateSupplierPurchaseOrderLineRequest(
    @NotNull(message = "stockItemId is required")
    UUID stockItemId,
    @Positive(message = "quantity must be greater than zero")
    int quantity,
    @NotNull(message = "unitCost is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "unitCost must be greater than zero")
    BigDecimal unitCost
) {
}
