package uk.ac.bnu.wms.orders.application.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderLineResponse(
    UUID stockItemId,
    String productName,
    int quantity,
    BigDecimal unitSalePrice,
    BigDecimal lineTotal
) {
}
