package uk.ac.bnu.wms.supplier.application;

import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import uk.ac.bnu.wms.inventory.domain.StockItemRepository;
import uk.ac.bnu.wms.shared.application.BusinessRuleViolationException;
import uk.ac.bnu.wms.shared.application.ResourceNotFoundException;
import uk.ac.bnu.wms.supplier.application.dto.CreateSupplierRequest;
import uk.ac.bnu.wms.supplier.application.dto.SupplierResponse;
import uk.ac.bnu.wms.supplier.application.dto.UpdateSupplierRequest;
import uk.ac.bnu.wms.supplier.domain.Supplier;
import uk.ac.bnu.wms.supplier.domain.SupplierPurchaseOrderRepository;
import uk.ac.bnu.wms.supplier.domain.SupplierRepository;

@Service
public class SupplierApplicationService {

    private final SupplierRepository supplierRepository;
    private final StockItemRepository stockItemRepository;
    private final SupplierPurchaseOrderRepository purchaseOrderRepository;

    public SupplierApplicationService(
        SupplierRepository supplierRepository,
        StockItemRepository stockItemRepository,
        SupplierPurchaseOrderRepository purchaseOrderRepository
    ) {
        this.supplierRepository = supplierRepository;
        this.stockItemRepository = stockItemRepository;
        this.purchaseOrderRepository = purchaseOrderRepository;
    }

    public List<SupplierResponse> listSuppliers() {
        return supplierRepository.findAll().stream()
            .map(this::toResponse)
            .toList();
    }

    public SupplierResponse getSupplier(UUID supplierId) {
        return toResponse(findSupplier(supplierId));
    }

    /**
     * Creates suppliers as active records so they can be linked to inventory immediately.
     */
    public SupplierResponse createSupplier(CreateSupplierRequest request) {
        Supplier supplier = new Supplier(
            UUID.randomUUID(),
            request.name(),
            request.contactName(),
            request.email(),
            request.phoneNumber(),
            true
        );
        return toResponse(supplierRepository.save(supplier));
    }

    /**
     * Applies profile and status changes through entity methods so identity and validation stay stable.
     */
    public SupplierResponse updateSupplier(UUID supplierId, UpdateSupplierRequest request) {
        Supplier supplier = findSupplier(supplierId);
        supplier.updateProfile(request.name(), request.contactName(), request.email(), request.phoneNumber());
        if (request.active()) {
            supplier.activate();
        } else {
            supplier.deactivate();
        }
        return toResponse(supplierRepository.save(supplier));
    }

    /**
     * Prevents deleting a supplier that still owns stock items, preserving aggregate consistency.
     */
    public void deleteSupplier(UUID supplierId) {
        findSupplier(supplierId);
        if (!stockItemRepository.findBySupplierId(supplierId).isEmpty()) {
            throw new BusinessRuleViolationException("Cannot delete a supplier that still has stock items");
        }
        if (!purchaseOrderRepository.findBySupplierId(supplierId).isEmpty()) {
            throw new BusinessRuleViolationException("Cannot delete a supplier that still has purchase orders");
        }
        supplierRepository.deleteById(supplierId);
    }

    private Supplier findSupplier(UUID supplierId) {
        return supplierRepository.findById(supplierId)
            .orElseThrow(() -> new ResourceNotFoundException("Supplier not found: " + supplierId));
    }

    private SupplierResponse toResponse(Supplier supplier) {
        return new SupplierResponse(
            supplier.getId(),
            supplier.getName(),
            supplier.getContactName(),
            supplier.getEmail(),
            supplier.getPhoneNumber(),
            supplier.isActive()
        );
    }
}
