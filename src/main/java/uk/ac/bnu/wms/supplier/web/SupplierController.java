package uk.ac.bnu.wms.supplier.web;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.bnu.wms.supplier.application.SupplierApplicationService;
import uk.ac.bnu.wms.supplier.application.dto.CreateSupplierRequest;
import uk.ac.bnu.wms.supplier.application.dto.SupplierResponse;
import uk.ac.bnu.wms.supplier.application.dto.UpdateSupplierRequest;

@RestController
@RequestMapping("/api/suppliers")
public class SupplierController {

    private final SupplierApplicationService supplierApplicationService;

    public SupplierController(SupplierApplicationService supplierApplicationService) {
        this.supplierApplicationService = supplierApplicationService;
    }

    @GetMapping
    public List<SupplierResponse> listSuppliers() {
        return supplierApplicationService.listSuppliers();
    }

    @GetMapping("/{supplierId}")
    public SupplierResponse getSupplier(@PathVariable UUID supplierId) {
        return supplierApplicationService.getSupplier(supplierId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SupplierResponse createSupplier(@Valid @RequestBody CreateSupplierRequest request) {
        return supplierApplicationService.createSupplier(request);
    }

    @PutMapping("/{supplierId}")
    public SupplierResponse updateSupplier(@PathVariable UUID supplierId, @Valid @RequestBody UpdateSupplierRequest request) {
        return supplierApplicationService.updateSupplier(supplierId, request);
    }

    @DeleteMapping("/{supplierId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSupplier(@PathVariable UUID supplierId) {
        supplierApplicationService.deleteSupplier(supplierId);
    }
}

