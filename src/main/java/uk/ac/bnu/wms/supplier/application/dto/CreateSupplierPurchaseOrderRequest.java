package uk.ac.bnu.wms.supplier.application.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record CreateSupplierPurchaseOrderRequest(
    @NotEmpty(message = "orderLines must contain at least one line")
    List<@Valid CreateSupplierPurchaseOrderLineRequest> orderLines
) {
}
