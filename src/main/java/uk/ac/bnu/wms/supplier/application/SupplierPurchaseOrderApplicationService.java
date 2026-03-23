package uk.ac.bnu.wms.supplier.application;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import uk.ac.bnu.wms.finance.domain.FinancialTransactionRepository;
import uk.ac.bnu.wms.finance.domain.PurchaseTransaction;
import uk.ac.bnu.wms.inventory.domain.StockItem;
import uk.ac.bnu.wms.inventory.domain.StockItemRepository;
import uk.ac.bnu.wms.shared.application.BusinessRuleViolationException;
import uk.ac.bnu.wms.shared.application.ResourceNotFoundException;
import uk.ac.bnu.wms.supplier.application.dto.CreateSupplierPurchaseOrderRequest;
import uk.ac.bnu.wms.supplier.application.dto.SupplierPurchaseOrderLineResponse;
import uk.ac.bnu.wms.supplier.application.dto.SupplierPurchaseOrderResponse;
import uk.ac.bnu.wms.supplier.domain.Supplier;
import uk.ac.bnu.wms.supplier.domain.SupplierPurchaseOrder;
import uk.ac.bnu.wms.supplier.domain.SupplierPurchaseOrderLine;
import uk.ac.bnu.wms.supplier.domain.SupplierPurchaseOrderRepository;
import uk.ac.bnu.wms.supplier.domain.SupplierRepository;

@Service
public class SupplierPurchaseOrderApplicationService {

    private final SupplierPurchaseOrderRepository purchaseOrderRepository;
    private final SupplierRepository supplierRepository;
    private final StockItemRepository stockItemRepository;
    private final FinancialTransactionRepository financialTransactionRepository;

    public SupplierPurchaseOrderApplicationService(
        SupplierPurchaseOrderRepository purchaseOrderRepository,
        SupplierRepository supplierRepository,
        StockItemRepository stockItemRepository,
        FinancialTransactionRepository financialTransactionRepository
    ) {
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.supplierRepository = supplierRepository;
        this.stockItemRepository = stockItemRepository;
        this.financialTransactionRepository = financialTransactionRepository;
    }

    public List<SupplierPurchaseOrderResponse> listPurchaseOrders() {
        return purchaseOrderRepository.findAll().stream()
            .map(this::toResponse)
            .toList();
    }

    public List<SupplierPurchaseOrderResponse> listPurchaseOrdersForSupplier(UUID supplierId) {
        findSupplier(supplierId);
        return purchaseOrderRepository.findBySupplierId(supplierId).stream()
            .map(this::toResponse)
            .toList();
    }

    public SupplierPurchaseOrderResponse getPurchaseOrder(UUID purchaseOrderId) {
        return toResponse(findPurchaseOrder(purchaseOrderId));
    }

    /**
     * Builds purchase orders from validated stock items so procurement rules remain centralised in one workflow.
     */
    public SupplierPurchaseOrderResponse createPurchaseOrder(UUID supplierId, CreateSupplierPurchaseOrderRequest request) {
        Supplier supplier = findSupplier(supplierId);
        if (!supplier.isActive()) {
            throw new BusinessRuleViolationException("Purchase orders can only be created for active suppliers");
        }

        List<SupplierPurchaseOrderLine> orderLines = request.orderLines().stream()
            .map(lineRequest -> {
                StockItem stockItem = findStockItem(lineRequest.stockItemId());
                if (!stockItem.getSupplierId().equals(supplierId)) {
                    throw new BusinessRuleViolationException(
                        stockItem.getName() + " does not belong to supplier " + supplier.getName()
                    );
                }

                return new SupplierPurchaseOrderLine(
                    stockItem.getId(),
                    stockItem.getName(),
                    lineRequest.quantity(),
                    lineRequest.unitCost()
                );
            })
            .toList();

        SupplierPurchaseOrder purchaseOrder = new SupplierPurchaseOrder(
            UUID.randomUUID(),
            supplierId,
            LocalDate.now(),
            uk.ac.bnu.wms.supplier.domain.SupplierPurchaseOrderStatus.PLACED,
            null,
            orderLines
        );

        return toResponse(purchaseOrderRepository.save(purchaseOrder));
    }

    public SupplierPurchaseOrderResponse markInTransit(UUID purchaseOrderId) {
        SupplierPurchaseOrder purchaseOrder = findPurchaseOrder(purchaseOrderId);
        try {
            purchaseOrder.markInTransit();
        } catch (IllegalStateException exception) {
            throw new BusinessRuleViolationException(exception.getMessage());
        }
        return toResponse(purchaseOrderRepository.save(purchaseOrder));
    }

    public SupplierPurchaseOrderResponse receiveDelivery(UUID purchaseOrderId) {
        SupplierPurchaseOrder purchaseOrder = findPurchaseOrder(purchaseOrderId);

        try {
            purchaseOrder.receiveDelivery(LocalDate.now());
        } catch (IllegalStateException exception) {
            throw new BusinessRuleViolationException(exception.getMessage());
        }

        purchaseOrder.getOrderLines().forEach(orderLine -> {
            StockItem stockItem = findStockItem(orderLine.getStockItemId());
            stockItem.updateCatalogDetails(
                stockItem.getName(),
                stockItem.getSupplierId(),
                orderLine.getUnitCost(),
                stockItem.getReorderThreshold()
            );
            stockItem.receiveStock(orderLine.getQuantity());
            stockItemRepository.save(stockItem);
        });

        Supplier supplier = findSupplier(purchaseOrder.getSupplierId());
        financialTransactionRepository.save(new PurchaseTransaction(
            UUID.randomUUID(),
            "Purchase order delivery from " + supplier.getName(),
            purchaseOrder.getDeliveredOn(),
            purchaseOrder.totalValue()
        ));

        return toResponse(purchaseOrderRepository.save(purchaseOrder));
    }

    private SupplierPurchaseOrder findPurchaseOrder(UUID purchaseOrderId) {
        return purchaseOrderRepository.findById(purchaseOrderId)
            .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found: " + purchaseOrderId));
    }

    private Supplier findSupplier(UUID supplierId) {
        return supplierRepository.findById(supplierId)
            .orElseThrow(() -> new ResourceNotFoundException("Supplier not found: " + supplierId));
    }

    private StockItem findStockItem(UUID stockItemId) {
        return stockItemRepository.findById(stockItemId)
            .orElseThrow(() -> new ResourceNotFoundException("Stock item not found: " + stockItemId));
    }

    private SupplierPurchaseOrderResponse toResponse(SupplierPurchaseOrder purchaseOrder) {
        Supplier supplier = findSupplier(purchaseOrder.getSupplierId());
        List<SupplierPurchaseOrderLineResponse> orderLines = purchaseOrder.getOrderLines().stream()
            .map(orderLine -> new SupplierPurchaseOrderLineResponse(
                orderLine.getStockItemId(),
                orderLine.getProductName(),
                orderLine.getQuantity(),
                orderLine.getUnitCost(),
                orderLine.lineTotal()
            ))
            .toList();

        return new SupplierPurchaseOrderResponse(
            purchaseOrder.getId(),
            supplier.getId(),
            supplier.getName(),
            purchaseOrder.getOrderedOn(),
            purchaseOrder.getDeliveredOn(),
            purchaseOrder.getStatus(),
            purchaseOrder.totalValue(),
            orderLines
        );
    }
}
