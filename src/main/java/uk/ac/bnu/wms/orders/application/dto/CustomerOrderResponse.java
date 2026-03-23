package uk.ac.bnu.wms.orders.application.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import uk.ac.bnu.wms.orders.domain.OrderStatus;

public record CustomerOrderResponse(
    UUID id,
    String customerName,
    OrderStatus status,
    BigDecimal totalValue,
    List<OrderLineResponse> orderLines
) {
}
