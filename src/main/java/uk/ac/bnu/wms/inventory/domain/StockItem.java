package uk.ac.bnu.wms.inventory.domain;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

public final class StockItem {

    private final UUID id;
    private final String sku;
    private final String name;
    private final UUID supplierId;
    private final BigDecimal unitCost;
    private final int reorderThreshold;
    private int quantityOnHand;

    public StockItem(
        UUID id,
        String sku,
        String name,
        UUID supplierId,
        BigDecimal unitCost,
        int quantityOnHand,
        int reorderThreshold
    ) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.sku = requireText(sku, "sku");
        this.name = requireText(name, "name");
        this.supplierId = Objects.requireNonNull(supplierId, "supplierId must not be null");
        this.unitCost = Objects.requireNonNull(unitCost, "unitCost must not be null");
        this.quantityOnHand = requireNonNegative(quantityOnHand, "quantityOnHand");
        this.reorderThreshold = requireNonNegative(reorderThreshold, "reorderThreshold");
    }

    public UUID getId() {
        return id;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public UUID getSupplierId() {
        return supplierId;
    }

    public BigDecimal getUnitCost() {
        return unitCost;
    }

    public int getQuantityOnHand() {
        return quantityOnHand;
    }

    public int getReorderThreshold() {
        return reorderThreshold;
    }

    public void receiveStock(int receivedQuantity) {
        quantityOnHand += requirePositive(receivedQuantity, "receivedQuantity");
    }

    public void allocateStock(int allocationQuantity) {
        int requestedQuantity = requirePositive(allocationQuantity, "allocationQuantity");
        if (requestedQuantity > quantityOnHand) {
            throw new IllegalStateException("Cannot allocate more stock than is available");
        }
        quantityOnHand -= requestedQuantity;
    }

    public StockStatus calculateStatus() {
        if (quantityOnHand == 0) {
            return StockStatus.OUT_OF_STOCK;
        }
        if (quantityOnHand <= reorderThreshold) {
            return StockStatus.LOW;
        }
        return StockStatus.NORMAL;
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }

    private static int requireNonNegative(int value, String fieldName) {
        if (value < 0) {
            throw new IllegalArgumentException(fieldName + " must not be negative");
        }
        return value;
    }

    private static int requirePositive(int value, String fieldName) {
        if (value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be greater than zero");
        }
        return value;
    }
}

