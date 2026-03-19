package uk.ac.bnu.wms.inventory.application.dto;

import jakarta.validation.constraints.Positive;

public record ReceiveStockRequest(
    @Positive(message = "quantity must be greater than zero")
    int quantity
) {
}

