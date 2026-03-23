package uk.ac.bnu.wms.supplier.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class SupplierPurchaseOrder {

    private final UUID id;
    private final UUID supplierId;
    private final LocalDate orderedOn;
    private final List<SupplierPurchaseOrderLine> orderLines;
    private SupplierPurchaseOrderStatus status;
    private LocalDate deliveredOn;

    public SupplierPurchaseOrder(
        UUID id,
        UUID supplierId,
        LocalDate orderedOn,
        SupplierPurchaseOrderStatus status,
        LocalDate deliveredOn,
        List<SupplierPurchaseOrderLine> orderLines
    ) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.supplierId = Objects.requireNonNull(supplierId, "supplierId must not be null");
        this.orderedOn = Objects.requireNonNull(orderedOn, "orderedOn must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
        if (orderLines == null || orderLines.isEmpty()) {
            throw new IllegalArgumentException("orderLines must not be empty");
        }
        this.orderLines = List.copyOf(orderLines);
        this.deliveredOn = deliveredOn;

        if (status == SupplierPurchaseOrderStatus.DELIVERED && deliveredOn == null) {
            throw new IllegalArgumentException("deliveredOn must be provided for delivered purchase orders");
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getSupplierId() {
        return supplierId;
    }

    public LocalDate getOrderedOn() {
        return orderedOn;
    }

    public SupplierPurchaseOrderStatus getStatus() {
        return status;
    }

    public LocalDate getDeliveredOn() {
        return deliveredOn;
    }

    public List<SupplierPurchaseOrderLine> getOrderLines() {
        return orderLines;
    }

    public void markInTransit() {
        if (status != SupplierPurchaseOrderStatus.PLACED) {
            throw new IllegalStateException("Only placed purchase orders can move into transit");
        }
        status = SupplierPurchaseOrderStatus.IN_TRANSIT;
    }

    /**
     * Applies delivery as a state transition so callers cannot bypass the workflow or delivered date.
     */
    public void receiveDelivery(LocalDate deliveryDate) {
        if (status == SupplierPurchaseOrderStatus.DELIVERED) {
            throw new IllegalStateException("The purchase order has already been delivered");
        }
        status = SupplierPurchaseOrderStatus.DELIVERED;
        deliveredOn = Objects.requireNonNull(deliveryDate, "deliveryDate must not be null");
    }

    public BigDecimal totalValue() {
        return orderLines.stream()
            .map(SupplierPurchaseOrderLine::lineTotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
