package uk.ac.bnu.wms.supplier.application.dto;

import java.util.UUID;

public record SupplierResponse(
    UUID id,
    String name,
    String contactName,
    String email,
    String phoneNumber,
    boolean active
) {
}

