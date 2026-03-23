package uk.ac.bnu.wms.orders.application.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.UUID;

public record CreateOrderLineRequest(
    @NotNull(message = "stockItemId is required")
    UUID stockItemId,
    @Positive(message = "quantity must be greater than zero")
    int quantity,
    @NotNull(message = "unitSalePrice is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "unitSalePrice must be greater than zero")
    BigDecimal unitSalePrice
) {
}
