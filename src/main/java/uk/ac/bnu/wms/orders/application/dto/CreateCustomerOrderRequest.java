package uk.ac.bnu.wms.orders.application.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record CreateCustomerOrderRequest(
    @NotBlank(message = "customerName is required")
    String customerName,
    @NotEmpty(message = "orderLines must not be empty")
    List<@Valid CreateOrderLineRequest> orderLines
) {
}
