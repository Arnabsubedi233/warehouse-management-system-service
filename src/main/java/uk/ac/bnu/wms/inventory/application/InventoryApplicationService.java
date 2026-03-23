package uk.ac.bnu.wms.inventory.application;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import uk.ac.bnu.wms.finance.domain.FinancialTransactionRepository;
import uk.ac.bnu.wms.finance.domain.PurchaseTransaction;
import uk.ac.bnu.wms.inventory.application.dto.CreateStockItemRequest;
import uk.ac.bnu.wms.inventory.application.dto.LowStockAlertResponse;
import uk.ac.bnu.wms.inventory.application.dto.ReceiveStockRequest;
import uk.ac.bnu.wms.inventory.application.dto.StockItemResponse;
import uk.ac.bnu.wms.inventory.application.dto.UpdateStockItemRequest;
import uk.ac.bnu.wms.inventory.domain.StockItem;
import uk.ac.bnu.wms.inventory.domain.StockItemRepository;
import uk.ac.bnu.wms.inventory.domain.StockStatus;
import uk.ac.bnu.wms.shared.application.BusinessRuleViolationException;
import uk.ac.bnu.wms.shared.application.ResourceNotFoundException;
import uk.ac.bnu.wms.supplier.domain.Supplier;
import uk.ac.bnu.wms.supplier.domain.SupplierRepository;

@Service
public class InventoryApplicationService {

    private final StockItemRepository stockItemRepository;
    private final SupplierRepository supplierRepository;
    private final FinancialTransactionRepository financialTransactionRepository;

    public InventoryApplicationService(
        StockItemRepository stockItemRepository,
        SupplierRepository supplierRepository,
        FinancialTransactionRepository financialTransactionRepository
    ) {
        this.stockItemRepository = stockItemRepository;
        this.supplierRepository = supplierRepository;
        this.financialTransactionRepository = financialTransactionRepository;
    }

    public List<StockItemResponse> listStockItems() {
        return stockItemRepository.findAll().stream()
            .map(this::toResponse)
            .toList();
    }

    public StockItemResponse getStockItem(UUID stockItemId) {
        return toResponse(findStockItem(stockItemId));
    }

    public List<LowStockAlertResponse> listLowStockAlerts() {
        return stockItemRepository.findAll().stream()
            .filter(item -> item.calculateStatus() != StockStatus.NORMAL)
            .map(item -> new LowStockAlertResponse(
                item.getId(),
                item.getSku(),
                item.getName(),
                item.getQuantityOnHand(),
                item.getReorderThreshold(),
                item.calculateStatus()
            ))
            .toList();
    }

    /**
     * Creates inventory items with supplier validation up front so downstream workflows can trust the reference.
     */
    public StockItemResponse createStockItem(CreateStockItemRequest request) {
        if (stockItemRepository.findBySku(request.sku()).isPresent()) {
            throw new BusinessRuleViolationException("A stock item with SKU " + request.sku() + " already exists");
        }
        ensureSupplierExists(request.supplierId());
        StockItem stockItem = new StockItem(
            UUID.randomUUID(),
            request.sku(),
            request.name(),
            request.supplierId(),
            request.unitCost(),
            request.quantityOnHand(),
            request.reorderThreshold()
        );
        return toResponse(stockItemRepository.save(stockItem));
    }

    /**
     * Updates catalogue attributes without exposing raw field mutation outside the aggregate.
     */
    public StockItemResponse updateStockItem(UUID stockItemId, UpdateStockItemRequest request) {
        ensureSupplierExists(request.supplierId());
        StockItem stockItem = findStockItem(stockItemId);
        stockItem.updateCatalogDetails(
            request.name(),
            request.supplierId(),
            request.unitCost(),
            request.reorderThreshold()
        );
        return toResponse(stockItemRepository.save(stockItem));
    }

    public StockItemResponse receiveStock(UUID stockItemId, ReceiveStockRequest request) {
        StockItem stockItem = findStockItem(stockItemId);
        stockItem.receiveStock(request.quantity());
        StockItem savedStockItem = stockItemRepository.save(stockItem);
        financialTransactionRepository.save(new PurchaseTransaction(
            UUID.randomUUID(),
            "Stock receipt for " + savedStockItem.getName(),
            LocalDate.now(),
            savedStockItem.getUnitCost().multiply(BigDecimal.valueOf(request.quantity()))
        ));
        return toResponse(savedStockItem);
    }

    private StockItem findStockItem(UUID stockItemId) {
        return stockItemRepository.findById(stockItemId)
            .orElseThrow(() -> new ResourceNotFoundException("Stock item not found: " + stockItemId));
    }

    private Supplier ensureSupplierExists(UUID supplierId) {
        return supplierRepository.findById(supplierId)
            .orElseThrow(() -> new ResourceNotFoundException("Supplier not found: " + supplierId));
    }

    private StockItemResponse toResponse(StockItem stockItem) {
        Supplier supplier = ensureSupplierExists(stockItem.getSupplierId());
        return new StockItemResponse(
            stockItem.getId(),
            stockItem.getSku(),
            stockItem.getName(),
            stockItem.getSupplierId(),
            supplier.getName(),
            stockItem.getUnitCost(),
            stockItem.getQuantityOnHand(),
            stockItem.getReorderThreshold(),
            stockItem.calculateStatus()
        );
    }
}
