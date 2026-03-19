package uk.ac.bnu.wms.supplier.application.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UpdateSupplierRequest(
    @NotBlank(message = "name is required")
    String name,
    @NotBlank(message = "contactName is required")
    String contactName,
    @NotBlank(message = "email is required")
    @Email(message = "email must be valid")
    String email,
    @NotBlank(message = "phoneNumber is required")
    String phoneNumber,
    boolean active
) {
}

