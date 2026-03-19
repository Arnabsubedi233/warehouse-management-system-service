package uk.ac.bnu.wms.inventory.application.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.util.UUID;

public record CreateStockItemRequest(
    @NotBlank(message = "sku is required")
    String sku,
    @NotBlank(message = "name is required")
    String name,
    @NotNull(message = "supplierId is required")
    UUID supplierId,
    @NotNull(message = "unitCost is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "unitCost must be greater than zero")
    BigDecimal unitCost,
    @PositiveOrZero(message = "quantityOnHand must not be negative")
    int quantityOnHand,
    @PositiveOrZero(message = "reorderThreshold must not be negative")
    int reorderThreshold
) {
}

